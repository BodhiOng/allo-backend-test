package com.allobank.backend.settlement;

import com.allobank.backend.expense.CreateExpenseRequest;
import com.allobank.backend.group.BillGroup;
import com.allobank.backend.group.BillGroupService;
import com.allobank.backend.group.CreateGroupRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettlementServiceTest {
        @Test
        void calculatesBalancesAndMinimalTransactions() {
                BillGroupService groupService = new BillGroupService();
                BillGroup group = groupService.createGroup(new CreateGroupRequest(
                                "Trip",
                                List.of("Alice", "Bob", "Carol")));
                groupService.addExpense(group.getId(), new CreateExpenseRequest(
                                "Hotel",
                                "Alice",
                                new BigDecimal("90.00"),
                                List.of("Alice", "Bob", "Carol")));
                groupService.addExpense(group.getId(), new CreateExpenseRequest(
                                "Dinner",
                                "Bob",
                                new BigDecimal("30.00"),
                                List.of("Bob", "Carol")));

                SettlementResponse settlement = new SettlementService(
                                groupService,
                                new ServiceChargeCalculator("JohnDoe47")).calculate(group.getId());

                assertEquals(new BigDecimal("60.00"), settlement.balances().get("Alice"));
                assertEquals(new BigDecimal("-15.00"), settlement.balances().get("Bob"));
                assertEquals(new BigDecimal("-45.00"), settlement.balances().get("Carol"));
                assertEquals(2, settlement.transactions().size());
                assertEquals("Carol", settlement.transactions().get(0).from());
                assertEquals("Alice", settlement.transactions().get(0).to());
                assertEquals(new BigDecimal("45.00"), settlement.transactions().get(0).amount());
                assertEquals(new BigDecimal("0.00"), settlement.serviceChargeAmount());
        }
}
