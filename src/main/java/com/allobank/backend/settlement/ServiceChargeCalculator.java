package com.allobank.backend.settlement;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ServiceChargeCalculator {
    private final String githubUsername;

    public ServiceChargeCalculator(@Value("${app.github-username:}") String githubUsername) {
        this.githubUsername = githubUsername;
    }

    public int percentage() {
        if (githubUsername.isBlank()) {
            throw new IllegalStateException("app.github-username must be configured");
        }

        return githubUsername.toLowerCase(java.util.Locale.ROOT)
                .chars()
                .sum() % 10;
    }

    public BigDecimal amount(BigDecimal totalExpenses) {
        return totalExpenses
                .multiply(BigDecimal.valueOf(percentage()))
                .divide(BigDecimal.valueOf(100))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
