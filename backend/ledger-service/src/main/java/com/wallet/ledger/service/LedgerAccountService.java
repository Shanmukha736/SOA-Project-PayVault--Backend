package com.wallet.ledger.service;

import com.wallet.ledger.dto.LedgerAccountRequest;
import com.wallet.ledger.dto.LedgerAccountResponse;
import com.wallet.ledger.entity.LedgerAccount;
import com.wallet.ledger.enums.LedgerAccountStatus;
import com.wallet.ledger.exception.LedgerConflictException;
import com.wallet.ledger.exception.LedgerValidationException;
import com.wallet.ledger.repository.LedgerAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class LedgerAccountService {
    private final LedgerAccountRepository repository;

    public LedgerAccountService(LedgerAccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LedgerAccountResponse create(LedgerAccountRequest request) {
        if (request.getExternalWalletId() == null) {
            throw new LedgerValidationException("External wallet ID is required");
        }
        if (request.getCurrency() == null || request.getCurrency().isBlank()) {
            throw new LedgerValidationException("Currency is required");
        }
        var existing = repository.findByExternalWalletId(request.getExternalWalletId());
        if (existing.isPresent()) {
            throw new LedgerConflictException("Ledger account already exists for wallet " + request.getExternalWalletId());
        }
        LedgerAccount account = new LedgerAccount();
        account.setExternalWalletId(request.getExternalWalletId());
        account.setAccountType(request.getAccountType());
        account.setCurrency(request.getCurrency().trim().toUpperCase(Locale.ROOT));
        account.setStatus(LedgerAccountStatus.ACTIVE);
        LocalDateTime now = LocalDateTime.now();
        account.setCreatedAt(now);
        account.setUpdatedAt(now);
        return toResponse(repository.save(account));
    }

    @Transactional(readOnly = true)
    public LedgerAccountResponse get(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new LedgerValidationException("Ledger account not found: " + id));
    }

    @Transactional(readOnly = true)
    public LedgerAccount getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LedgerValidationException("Ledger account not found: " + id));
    }

    public LedgerAccountResponse toResponse(LedgerAccount account) {
        LedgerAccountResponse response = new LedgerAccountResponse();
        response.setId(account.getId());
        response.setExternalWalletId(account.getExternalWalletId());
        response.setAccountType(account.getAccountType());
        response.setCurrency(account.getCurrency());
        response.setStatus(account.getStatus());
        response.setCreatedAt(account.getCreatedAt());
        return response;
    }
}
