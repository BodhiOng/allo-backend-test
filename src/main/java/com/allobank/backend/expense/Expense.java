package com.allobank.backend.expense;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record Expense(
        UUID id,
        String description,
        String payer,
        BigDecimal amount,
        List<String> beneficiaries
) {
    public Expense {
        beneficiaries = List.copyOf(beneficiaries);
    }
}
