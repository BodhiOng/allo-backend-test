package com.allobank.backend.group;

import com.allobank.backend.expense.CreateExpenseRequest;
import com.allobank.backend.expense.Expense;
import com.allobank.backend.expense.SplitStrategy;
import com.allobank.backend.payment.CreatePaymentRequest;
import com.allobank.backend.payment.Payment;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.LinkedHashMap;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BillGroupService {
    private final Map<UUID, BillGroup> groups = new ConcurrentHashMap<>();

    public BillGroup createGroup(CreateGroupRequest request) {
        if (request.participants().stream().distinct().count() != request.participants().size()) {
            throw new BadRequestException("participants must be unique");
        }

        BillGroup group = new BillGroup(UUID.randomUUID(), request.name().trim(), request.participants());
        groups.put(group.getId(), group);
        return group;
    }

    public Expense addExpense(UUID groupId, CreateExpenseRequest request) {
        BillGroup group = getGroup(groupId);

        if (!group.getParticipants().contains(request.payer())) {
            throw new BadRequestException("payer must be a group participant");
        }
        if (request.beneficiaries().stream().anyMatch(participant -> !group.getParticipants().contains(participant))) {
            throw new BadRequestException("all beneficiaries must be group participants");
        }
        if (request.beneficiaries().stream().distinct().count() != request.beneficiaries().size()) {
            throw new BadRequestException("beneficiaries must be unique");
        }

        SplitStrategy strategy = request.splitStrategy() == null ? SplitStrategy.EQUAL : request.splitStrategy();
        Map<String, BigDecimal> splitValues = request.splitValues() == null
                ? Map.of()
                : new LinkedHashMap<>(request.splitValues());
        validateSplit(group, request, strategy, splitValues);

        Expense expense = new Expense(
                UUID.randomUUID(),
                request.description().trim(),
                request.payer(),
                request.amount(),
                request.beneficiaries(),
                strategy,
                splitValues,
                request.category() == null || request.category().isBlank() ? "other" : request.category().trim(),
                Instant.now()
        );
        group.addExpense(expense);
        return expense;
    }

    public Payment addPayment(UUID groupId, CreatePaymentRequest request) {
        BillGroup group = getGroup(groupId);
        if (!group.getParticipants().contains(request.from()) || !group.getParticipants().contains(request.to())) {
            throw new BadRequestException("payment participants must belong to the group");
        }
        if (request.from().equals(request.to())) {
            throw new BadRequestException("payment from and to must be different");
        }

        Payment payment = new Payment(UUID.randomUUID(), request.from(), request.to(), request.amount(), Instant.now());
        group.addPayment(payment);
        return payment;
    }

    private void validateSplit(
            BillGroup group,
            CreateExpenseRequest request,
            SplitStrategy strategy,
            Map<String, BigDecimal> splitValues
    ) {
        if (strategy == SplitStrategy.EQUAL) {
            if (!splitValues.isEmpty()) {
                throw new BadRequestException("splitValues must be empty for an equal split");
            }
            return;
        }
        if (!splitValues.keySet().equals(new java.util.HashSet<>(request.beneficiaries()))) {
            throw new BadRequestException("splitValues must contain exactly the beneficiaries");
        }
        if (splitValues.values().stream().anyMatch(value -> value == null || value.signum() < 0)) {
            throw new BadRequestException("split values must not be negative");
        }

        BigDecimal total = splitValues.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = strategy == SplitStrategy.PERCENTAGE
                ? BigDecimal.valueOf(100)
                : request.amount();
        if (total.setScale(2, RoundingMode.HALF_UP).compareTo(expected.setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new BadRequestException(strategy == SplitStrategy.PERCENTAGE
                    ? "percentage split values must total 100"
                    : "exact amount split values must total the expense amount");
        }
    }

    public BillGroup getGroup(UUID groupId) {
        BillGroup group = groups.get(groupId);
        if (group == null) {
            throw new ResourceNotFoundException("group not found: " + groupId);
        }
        return group;
    }
}
