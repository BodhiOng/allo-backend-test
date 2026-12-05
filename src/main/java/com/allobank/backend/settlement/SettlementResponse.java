package com.allobank.backend.settlement;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record SettlementResponse(
        UUID groupId,
        String groupName,
        Map<String, BigDecimal> balances,
        List<SettlementTransaction> transactions,
        @JsonProperty("service_charge_pct") int serviceChargePct,
        @JsonProperty("service_charge_amount") BigDecimal serviceChargeAmount
) {
}
