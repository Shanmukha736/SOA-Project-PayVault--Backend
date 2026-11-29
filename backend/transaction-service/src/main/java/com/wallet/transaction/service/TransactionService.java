
package com.wallet.transaction.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wallet.transaction.client.LedgerClient;
import com.wallet.transaction.client.WalletClient;
import com.wallet.transaction.dto.SendMoneyRequest;
import com.wallet.transaction.dto.TransactionResponse;
import com.wallet.transaction.entity.Transaction;
import com.wallet.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletClient walletClient;
    private final LedgerClient ledgerClient;
    private final ObjectMapper objectMapper;

    public TransactionService(
            TransactionRepository transactionRepository,
            WalletClient walletClient,
            LedgerClient ledgerClient,
            ObjectMapper objectMapper) {

        this.transactionRepository = transactionRepository;
        this.walletClient = walletClient;
        this.ledgerClient = ledgerClient;
        this.objectMapper = objectMapper;
    }

    public List<TransactionResponse> getAllTransactions() {

        return transactionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponse sendMoney(
            Long senderWalletId,
            SendMoneyRequest request,
            String authorizationHeader) {

        // 1. Validate request

        if (senderWalletId == null) {
            throw new IllegalArgumentException(
                    "Sender wallet ID is required");
        }

        if (request.getReceiverWalletId() == null) {
            throw new IllegalArgumentException(
                    "Receiver wallet ID is required");
        }

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (senderWalletId.equals(request.getReceiverWalletId())) {
            throw new IllegalArgumentException(
                    "Sender and receiver wallets must be different");
        }

        // 2. Validate sender wallet

        String senderWalletJson = walletClient.getWallet(
                senderWalletId,
                authorizationHeader);

        JsonNode senderWallet = parseJson(senderWalletJson);

        validateWallet(senderWallet, "Sender");

        // 3. Validate receiver wallet

        String receiverWalletJson = walletClient.getWallet(
                request.getReceiverWalletId(),
                authorizationHeader);

        JsonNode receiverWallet = parseJson(receiverWalletJson);

        validateWallet(receiverWallet, "Receiver");

        // 4. Validate currencies

        String currency = senderWallet.get("currency").asText();

        String receiverCurrency =
                receiverWallet.get("currency").asText();

        if (!currency.equalsIgnoreCase(receiverCurrency)) {
            throw new IllegalArgumentException(
                    "Sender and receiver wallet currencies must match");
        }

        // 5. Check sender balance

        BigDecimal senderBalance =
                senderWallet.get("balance").decimalValue();

        if (senderBalance.compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient balance");
        }

        // 6. Debit sender wallet

        String debitRequest = """
                {
                    "amount": %s
                }
                """.formatted(request.getAmount().toPlainString());

        walletClient.debit(
                senderWalletId,
                authorizationHeader,
                debitRequest);

        // 7. Credit receiver wallet

        String depositRequest = """
                {
                    "amount": %s
                }
                """.formatted(request.getAmount().toPlainString());

        try {

            walletClient.deposit(
                    request.getReceiverWalletId(),
                    authorizationHeader,
                    depositRequest);

        } catch (Exception exception) {

            // Compensate sender debit if receiver credit fails.

            try {
                walletClient.deposit(
                        senderWalletId,
                        authorizationHeader,
                        depositRequest);

            } catch (Exception compensationException) {
                exception.addSuppressed(compensationException);
            }

            throw new IllegalStateException(
                    "Receiver credit failed. Sender compensation was attempted.",
                    exception);
        }

        // 8. Create transaction with PENDING status

        Transaction transaction = new Transaction();

        transaction.setSenderWalletId(senderWalletId);
        transaction.setReceiverWalletId(
                request.getReceiverWalletId());
        transaction.setAmount(request.getAmount());
        transaction.setStatus("PENDING");
        transaction.setDescription(request.getDescription());
        transaction.setCreatedAt(LocalDateTime.now());

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // 9. Post transaction to independent Ledger Service

        try {

            ledgerClient.createEntry(
                    savedTransaction.getId(),
                    senderWalletId,
                    request.getReceiverWalletId(),
                    request.getAmount(),
                    currency,
                    request.getDescription()
            );

            // Ledger posting succeeded.

            savedTransaction.setStatus("SUCCESS");

            transactionRepository.save(savedTransaction);

        } catch (Exception ledgerException) {

            // 10. Compensate wallet transfer if ledger posting fails.

            try {

                // Debit receiver to reverse the credit.

                walletClient.debit(
                        request.getReceiverWalletId(),
                        authorizationHeader,
                        debitRequest);

                // Credit sender to restore original balance.

                walletClient.deposit(
                        senderWalletId,
                        authorizationHeader,
                        depositRequest);

            } catch (Exception compensationException) {

                ledgerException.addSuppressed(
                        compensationException);
            }

            savedTransaction.setStatus("FAILED");

            transactionRepository.save(savedTransaction);

            throw new IllegalStateException(
                    "Ledger posting failed. Wallet compensation was attempted.",
                    ledgerException);
        }

        return toResponse(savedTransaction);
    }

    public List<TransactionResponse> getTransactions(Long walletId) {

        return transactionRepository
                .findBySenderWalletIdOrReceiverWalletId(
                        walletId, walletId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponse getTransaction(Long id) {

        Transaction transaction =
                transactionRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Transaction not found"));

        return toResponse(transaction);
    }

    private JsonNode parseJson(String json) {

        try {

            return objectMapper.readTree(json);

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Invalid response received from Wallet Service",
                    exception);
        }
    }

    private void validateWallet(
            JsonNode wallet,
            String walletType) {

        if (wallet == null ||
                wallet.get("id") == null ||
                wallet.get("balance") == null ||
                wallet.get("currency") == null ||
                wallet.get("status") == null) {

            throw new IllegalStateException(
                    walletType + " wallet response is incomplete");
        }

        String status = wallet.get("status").asText();

        if (!"ACTIVE".equalsIgnoreCase(status)) {

            throw new IllegalStateException(
                    walletType + " wallet is inactive");
        }
    }

    private TransactionResponse toResponse(
            Transaction transaction) {

        TransactionResponse response =
                new TransactionResponse();

        response.setId(transaction.getId());
        response.setSenderWalletId(
                transaction.getSenderWalletId());
        response.setReceiverWalletId(
                transaction.getReceiverWalletId());
        response.setAmount(transaction.getAmount());
        response.setStatus(transaction.getStatus());
        response.setDescription(transaction.getDescription());
        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }
}
