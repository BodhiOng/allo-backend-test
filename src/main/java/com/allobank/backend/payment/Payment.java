package com.allobank.backend.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Payment(
        UUID id,
        String from,
        String to,
        BigDecimal amount,
        Instant createdAt
) {
}
