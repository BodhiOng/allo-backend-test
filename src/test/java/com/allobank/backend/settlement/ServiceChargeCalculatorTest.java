package com.allobank.backend.settlement;


import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServiceChargeCalculatorTest {
    @Test
    void calculatesPercentageFromLowercaseUsername() {
        ServiceChargeCalculator calculator = new ServiceChargeCalculator("JohnDoe47");

        assertEquals(0, calculator.percentage());
        assertEquals(new BigDecimal("0.00"), calculator.amount(new BigDecimal("850.00")));
    }
}
