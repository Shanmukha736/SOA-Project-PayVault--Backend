package com.wallet.ledger.service;

import com.wallet.ledger.dto.LedgerTransactionRequest;
import com.wallet.ledger.entity.LedgerAccount;
import com.wallet.ledger.enums.LedgerAccountStatus;
import com.wallet.ledger.enums.LedgerEntryType;
import com.wallet.ledger.exception.LedgerValidationException;
import com.wallet.ledger.repository.IdempotencyRecordRepository;
import com.wallet.ledger.repository.JournalEntryRepository;
import com.wallet.ledger.repository.LedgerAccountRepository;
import com.wallet.ledger.repository.LedgerEntryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LedgerPostingServiceTest {
    @Mock LedgerAccountRepository accountRepository;
    @Mock JournalEntryRepository journalRepository;
    @Mock LedgerEntryRepository ledgerEntryRepository;
    @Mock IdempotencyRecordRepository idempotencyRepository;

    private LedgerPostingService service;

    @BeforeEach
    void setUp() {
        service = new LedgerPostingService(
                accountRepository, journalRepository, ledgerEntryRepository, idempotencyRepository);
    }

    @Test
    void rejectsZeroAmount() {
        LedgerTransactionRequest request = request();
        request.setAmount(BigDecimal.ZERO);
        assertThrows(LedgerValidationException.class, () -> service.post(request));
    }

    @Test
    void rejectsInsufficientBalance() {
        LedgerTransactionRequest request = request();
        LedgerAccount sender = account(1L, 10L);
        LedgerAccount receiver = account(2L, 20L);
        when(idempotencyRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(journalRepository.findByTransactionId(any())).thenReturn(Optional.empty());
        when(accountRepository.findByExternalWalletIdForUpdate(10L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByExternalWalletIdForUpdate(20L)).thenReturn(Optional.of(receiver));
        when(ledgerEntryRepository.sumByAccountAndType(sender, LedgerEntryType.CREDIT))
                .thenReturn(BigDecimal.ZERO);
        when(ledgerEntryRepository.sumByAccountAndType(sender, LedgerEntryType.DEBIT))
                .thenReturn(BigDecimal.ZERO);

        assertThrows(LedgerValidationException.class, () -> service.post(request));
    }

    private LedgerTransactionRequest request() {
        LedgerTransactionRequest request = new LedgerTransactionRequest();
        request.setTransactionId("TX-100");
        request.setIdempotencyKey("idem-100");
        request.setSenderWalletId(10L);
        request.setReceiverWalletId(20L);
        request.setAmount(new BigDecimal("50.00"));
        request.setCurrency("INR");
        return request;
    }

    private LedgerAccount account(Long id, Long walletId) {
        LedgerAccount account = new LedgerAccount();
        account.setId(id);
        account.setExternalWalletId(walletId);
        account.setCurrency("INR");
        account.setStatus(LedgerAccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        return account;
    }
}
