package com.allobank.backend.settlement;

import java.math.BigDecimal;

public record SettlementTransaction(
        String from,
        String to,
        BigDecimal amount
) {
}
