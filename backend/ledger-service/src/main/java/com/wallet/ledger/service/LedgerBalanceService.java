package com.wallet.ledger.service;

import com.wallet.ledger.dto.LedgerBalanceResponse;
import com.wallet.ledger.entity.LedgerAccount;
import com.wallet.ledger.enums.LedgerEntryType;
import com.wallet.ledger.exception.LedgerValidationException;
import com.wallet.ledger.repository.LedgerAccountRepository;
import com.wallet.ledger.repository.LedgerEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class LedgerBalanceService {
    private final LedgerAccountRepository accountRepository;
    private final LedgerEntryRepository entryRepository;

    public LedgerBalanceService(LedgerAccountRepository accountRepository,
                                LedgerEntryRepository entryRepository) {
        this.accountRepository = accountRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly = true)
    public LedgerBalanceResponse getByAccountId(Long accountId) {
        LedgerAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new LedgerValidationException("Ledger account not found: " + accountId));
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public LedgerBalanceResponse getByWalletId(Long walletId) {
        LedgerAccount account = accountRepository.findByExternalWalletId(walletId)
                .orElseThrow(() -> new LedgerValidationException("Ledger account not found for wallet: " + walletId));
        return toResponse(account);
    }

    public LedgerBalanceResponse toResponse(LedgerAccount account) {
        BigDecimal credits = entryRepository.sumByAccountAndType(account, LedgerEntryType.CREDIT);
        BigDecimal debits = entryRepository.sumByAccountAndType(account, LedgerEntryType.DEBIT);
        LedgerBalanceResponse response = new LedgerBalanceResponse();
        response.setLedgerAccountId(account.getId());
        response.setExternalWalletId(account.getExternalWalletId());
        response.setBalance(credits.subtract(debits));
        response.setCurrency(account.getCurrency());
        return response;
    }
}
