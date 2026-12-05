package com.allobank.backend.settlement;

import com.allobank.backend.expense.Expense;
import com.allobank.backend.expense.SplitStrategy;
import com.allobank.backend.group.BillGroup;
import com.allobank.backend.group.BillGroupService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

@Service
public class SettlementService {
    private static final int MONEY_SCALE = 2;

    private final BillGroupService billGroupService;
    private final ServiceChargeCalculator serviceChargeCalculator;

    public SettlementService(
            BillGroupService billGroupService,
            ServiceChargeCalculator serviceChargeCalculator
    ) {
        this.billGroupService = billGroupService;
        this.serviceChargeCalculator = serviceChargeCalculator;
    }

    public SettlementResponse calculate(UUID groupId) {
        BillGroup group = billGroupService.getGroup(groupId);
        Map<String, BigDecimal> balances = calculateBalances(group);
        List<SettlementTransaction> transactions = createTransactions(balances);
        BigDecimal totalExpenses = group.getExpenses().stream()
                .map(Expense::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new SettlementResponse(
                group.getId(),
                group.getName(),
                balances,
                transactions,
                categoryTotals(group),
                group.getPayments(),
                serviceChargeCalculator.percentage(),
                serviceChargeCalculator.amount(totalExpenses)
        );
    }

    private Map<String, BigDecimal> calculateBalances(BillGroup group) {
        Map<String, BigDecimal> balances = new LinkedHashMap<>();
        group.getParticipants().forEach(participant -> balances.put(participant, BigDecimal.ZERO.setScale(MONEY_SCALE)));

        for (Expense expense : group.getExpenses()) {
            balances.computeIfPresent(expense.payer(), (participant, balance) -> balance.add(expense.amount()));
            List<BigDecimal> shares = splitAmounts(expense);
            for (int index = 0; index < expense.beneficiaries().size(); index++) {
                String beneficiary = expense.beneficiaries().get(index);
                BigDecimal share = shares.get(index);
                balances.computeIfPresent(beneficiary, (participant, balance) -> balance.subtract(share));
            }
        }

        group.getPayments().forEach(payment -> {
            balances.computeIfPresent(payment.from(), (participant, balance) -> balance.add(payment.amount()));
            balances.computeIfPresent(payment.to(), (participant, balance) -> balance.subtract(payment.amount()));
        });

        balances.replaceAll((participant, balance) -> balance.setScale(MONEY_SCALE, RoundingMode.HALF_UP));
        return balances;
    }

    private List<BigDecimal> splitAmounts(Expense expense) {
        if (expense.splitStrategy() == SplitStrategy.EXACT_AMOUNT) {
            return expense.beneficiaries().stream()
                    .map(beneficiary -> expense.splitValues().get(beneficiary).setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .toList();
        }
        if (expense.splitStrategy() == SplitStrategy.PERCENTAGE) {
            List<BigDecimal> shares = new ArrayList<>();
            BigDecimal assigned = BigDecimal.ZERO.setScale(MONEY_SCALE);
            for (int index = 0; index < expense.beneficiaries().size(); index++) {
                String beneficiary = expense.beneficiaries().get(index);
                BigDecimal share = index == expense.beneficiaries().size() - 1
                        ? expense.amount().setScale(MONEY_SCALE, RoundingMode.HALF_UP).subtract(assigned)
                        : expense.amount().multiply(expense.splitValues().get(beneficiary))
                        .divide(BigDecimal.valueOf(100), MONEY_SCALE, RoundingMode.DOWN);
                shares.add(share.setScale(MONEY_SCALE, RoundingMode.HALF_UP));
                assigned = assigned.add(share);
            }
            return shares;
        }
        return splitIntoCents(expense.amount(), expense.beneficiaries().size());
    }

    private Map<String, BigDecimal> categoryTotals(BillGroup group) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        group.getExpenses().forEach(expense -> totals.merge(
                expense.category(),
                expense.amount().setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                BigDecimal::add
        ));
        return totals;
    }

    private List<BigDecimal> splitIntoCents(BigDecimal amount, int people) {
        BigDecimal totalCents = amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP)
                .movePointRight(MONEY_SCALE);
        BigDecimal baseCents = totalCents.divideToIntegralValue(BigDecimal.valueOf(people));
        int remainder = totalCents.remainder(BigDecimal.valueOf(people)).intValueExact();
        List<BigDecimal> shares = new ArrayList<>();

        for (int index = 0; index < people; index++) {
            BigDecimal cents = baseCents.add(index < remainder ? BigDecimal.ONE : BigDecimal.ZERO);
            shares.add(cents.movePointLeft(MONEY_SCALE).setScale(MONEY_SCALE));
        }
        return shares;
    }

    private List<SettlementTransaction> createTransactions(Map<String, BigDecimal> balances) {
        List<Balance> creditors = balances.entrySet().stream()
                .filter(entry -> entry.getValue().signum() > 0)
                .map(entry -> new Balance(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(Balance::amount).reversed())
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        List<Balance> debtors = balances.entrySet().stream()
                .filter(entry -> entry.getValue().signum() < 0)
                .map(entry -> new Balance(entry.getKey(), entry.getValue().negate()))
                .sorted(Comparator.comparing(Balance::amount).reversed())
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        List<SettlementTransaction> transactions = new ArrayList<>();
        int creditorIndex = 0;
        int debtorIndex = 0;

        while (creditorIndex < creditors.size() && debtorIndex < debtors.size()) {
            Balance creditor = creditors.get(creditorIndex);
            Balance debtor = debtors.get(debtorIndex);
            BigDecimal amount = creditor.amount().min(debtor.amount()).setScale(MONEY_SCALE);
            transactions.add(new SettlementTransaction(debtor.name(), creditor.name(), amount));

            creditors.set(creditorIndex, creditor.subtract(amount));
            debtors.set(debtorIndex, debtor.subtract(amount));
            if (creditors.get(creditorIndex).amount().signum() == 0) creditorIndex++;
            if (debtors.get(debtorIndex).amount().signum() == 0) debtorIndex++;
        }
        return transactions;
    }

    private record Balance(String name, BigDecimal amount) {
        private Balance subtract(BigDecimal value) {
            return new Balance(name, amount.subtract(value));
        }
    }
}
