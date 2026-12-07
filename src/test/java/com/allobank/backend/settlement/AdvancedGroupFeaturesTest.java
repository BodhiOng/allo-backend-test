package com.allobank.backend.settlement;

import com.allobank.backend.expense.CreateExpenseRequest;
import com.allobank.backend.expense.SplitStrategy;
import com.allobank.backend.group.BillGroup;
import com.allobank.backend.group.BillGroupService;
import com.allobank.backend.group.CreateGroupRequest;
import com.allobank.backend.payment.CreatePaymentRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdvancedGroupFeaturesTest {
        @Test
        void supportsPercentageSplitsPaymentsCategoriesAndAuditTimestamps() {
                BillGroupService groupService = new BillGroupService();
                BillGroup group = groupService.createGroup(new CreateGroupRequest(
                                "Trip",
                                List.of("Alice", "Bob")));

                groupService.addExpense(group.getId(), new CreateExpenseRequest(
                                "Taxi",
                                "Alice",
                                new BigDecimal("100.00"),
                                List.of("Alice", "Bob"),
                                SplitStrategy.PERCENTAGE,
                                Map.of("Alice", new BigDecimal("25"), "Bob", new BigDecimal("75")),
                                "transport"));
                groupService.addPayment(group.getId(), new CreatePaymentRequest(
                                "Bob",
                                "Alice",
                                new BigDecimal("25.00")));

                SettlementResponse settlement = new SettlementService(
                                groupService,
                                new ServiceChargeCalculator("JohnDoe47")).calculate(group.getId());

                assertEquals(new BigDecimal("50.00"), settlement.balances().get("Alice"));
                assertEquals(new BigDecimal("-50.00"), settlement.balances().get("Bob"));
                assertEquals(new BigDecimal("100.00"), settlement.categoryTotals().get("transport"));
                assertEquals(1, settlement.payments().size());
                assertEquals(1, group.getExpenses().size());
                assertEquals("transport", group.getExpenses().get(0).category());
                assertEquals(true, group.getExpenses().get(0).createdAt() != null);
                assertEquals(true, settlement.payments().get(0).createdAt() != null);
        }
}
