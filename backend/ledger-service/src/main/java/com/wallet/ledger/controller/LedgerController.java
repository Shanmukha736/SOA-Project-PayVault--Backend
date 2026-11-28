package com.wallet.ledger.controller;

import com.wallet.ledger.dto.*;
import com.wallet.ledger.entity.LedgerEntry;
import com.wallet.ledger.repository.LedgerEntryRepository;
import com.wallet.ledger.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/ledger", "/ledger"})
public class LedgerController {
    private final LedgerAccountService accountService;
    private final LedgerBalanceService balanceService;
    private final LedgerPostingService postingService;
    private final LedgerReversalService reversalService;
    private final ReconciliationService reconciliationService;
    private final LedgerEntryRepository ledgerEntryRepository;

    public LedgerController(LedgerAccountService accountService,
                            LedgerBalanceService balanceService,
                            LedgerPostingService postingService,
                            LedgerReversalService reversalService,
                            ReconciliationService reconciliationService,
                            LedgerEntryRepository ledgerEntryRepository) {
        this.accountService = accountService;
        this.balanceService = balanceService;
        this.postingService = postingService;
        this.reversalService = reversalService;
        this.reconciliationService = reconciliationService;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @PostMapping("/accounts")
    public ResponseEntity<LedgerAccountResponse> createAccount(@Valid @RequestBody LedgerAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<LedgerAccountResponse> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.get(id));
    }

    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<LedgerBalanceResponse> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(balanceService.getByAccountId(id));
    }

    @GetMapping("/wallets/{walletId}/balance")
    public ResponseEntity<LedgerBalanceResponse> getWalletBalance(@PathVariable Long walletId) {
        return ResponseEntity.ok(balanceService.getByWalletId(walletId));
    }

    @PostMapping("/transactions")
    public ResponseEntity<JournalEntryResponse> postTransaction(@Valid @RequestBody LedgerTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postingService.post(request));
    }

    @PostMapping
    public ResponseEntity<JournalEntryResponse> postLegacyTransaction(@Valid @RequestBody LedgerTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postingService.post(request));
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<JournalEntryResponse> getTransaction(@PathVariable String transactionId) {
        return ResponseEntity.ok(postingService.getByTransactionId(transactionId));
    }

    @GetMapping("/entries")
    public ResponseEntity<List<LedgerEntryResponse>> getEntries() {
        List<LedgerEntryResponse> entries = ledgerEntryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toEntryResponse)
                .toList();
        return ResponseEntity.ok(entries);
    }

    @PostMapping("/reversals")
    public ResponseEntity<JournalEntryResponse> reverse(@Valid @RequestBody LedgerReversalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reversalService.reverse(request));
    }

    @GetMapping("/reconciliation")
    public ResponseEntity<ReconciliationResponse> reconciliation() {
        return ResponseEntity.ok(reconciliationService.reconcile());
    }

    private LedgerEntryResponse toEntryResponse(LedgerEntry entry) {
        LedgerEntryResponse response = new LedgerEntryResponse();
        response.setId(entry.getId());
        response.setJournalEntryId(entry.getJournalEntry().getId());
        response.setLedgerAccountId(entry.getLedgerAccount().getId());
        response.setExternalWalletId(entry.getLedgerAccount().getExternalWalletId());
        response.setEntryType(entry.getEntryType());
        response.setAmount(entry.getAmount());
        response.setCurrency(entry.getCurrency());
        response.setCreatedAt(entry.getCreatedAt());
        return response;
    }
}
