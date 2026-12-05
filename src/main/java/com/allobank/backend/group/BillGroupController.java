package com.allobank.backend.group;

import com.allobank.backend.expense.CreateExpenseRequest;
import com.allobank.backend.expense.Expense;
import com.allobank.backend.payment.CreatePaymentRequest;
import com.allobank.backend.payment.Payment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
public class BillGroupController {
    private final BillGroupService service;

    public BillGroupController(BillGroupService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillGroup createGroup(@Valid @RequestBody CreateGroupRequest request) {
        return service.createGroup(request);
    }

    @PostMapping("/{groupId}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(
            @PathVariable UUID groupId,
            @Valid @RequestBody CreateExpenseRequest request
    ) {
        return service.addExpense(groupId, request);
    }

    @PostMapping("/{groupId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment addPayment(
            @PathVariable UUID groupId,
            @Valid @RequestBody CreatePaymentRequest request
    ) {
        return service.addPayment(groupId, request);
    }
}
