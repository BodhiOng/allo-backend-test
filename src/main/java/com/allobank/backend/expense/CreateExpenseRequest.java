package com.allobank.backend.expense;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CreateExpenseRequest(
        @NotBlank(message = "description is required")
        String description,

        @NotBlank(message = "payer is required")
        String payer,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than zero")
        BigDecimal amount,

        @NotEmpty(message = "beneficiaries must not be empty")
        List<@NotBlank(message = "beneficiary names must not be blank") String> beneficiaries,

        SplitStrategy splitStrategy,

        Map<String, BigDecimal> splitValues,

        String category
) {
    public CreateExpenseRequest(
            String description,
            String payer,
            BigDecimal amount,
            List<String> beneficiaries
    ) {
        this(description, payer, amount, beneficiaries, null, null, null);
    }
}
