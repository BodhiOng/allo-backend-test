package com.allobank.backend.expense;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.time.Instant;

public record Expense(
        UUID id,
        String description,
        String payer,
        BigDecimal amount,
        List<String> beneficiaries,
        SplitStrategy splitStrategy,
        Map<String, BigDecimal> splitValues,
        String category,
        Instant createdAt
) {
    public Expense {
        beneficiaries = List.copyOf(beneficiaries);
        splitValues = splitValues == null ? Map.of() : Map.copyOf(splitValues);
    }
}
