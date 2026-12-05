package com.allobank.backend.group;

import com.allobank.backend.expense.CreateExpenseRequest;
import com.allobank.backend.expense.Expense;
import org.springframework.stereotype.Service;

import java.util.Map;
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

        Expense expense = new Expense(
                UUID.randomUUID(),
                request.description().trim(),
                request.payer(),
                request.amount(),
                request.beneficiaries()
        );
        group.addExpense(expense);
        return expense;
    }

    public BillGroup getGroup(UUID groupId) {
        BillGroup group = groups.get(groupId);
        if (group == null) {
            throw new ResourceNotFoundException("group not found: " + groupId);
        }
        return group;
    }
}
