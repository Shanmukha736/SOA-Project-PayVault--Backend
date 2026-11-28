package com.wallet.ledger.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ReconciliationResponse {
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private boolean balanced;
    private List<String> discrepancies = new ArrayList<>();

    public BigDecimal getTotalDebits() { return totalDebits; }
    public void setTotalDebits(BigDecimal totalDebits) { this.totalDebits = totalDebits; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }
    public boolean isBalanced() { return balanced; }
    public void setBalanced(boolean balanced) { this.balanced = balanced; }
    public List<String> getDiscrepancies() { return discrepancies; }
    public void setDiscrepancies(List<String> discrepancies) { this.discrepancies = discrepancies; }
}
