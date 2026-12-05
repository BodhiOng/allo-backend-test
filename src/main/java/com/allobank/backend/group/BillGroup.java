package com.allobank.backend.group;

import com.allobank.backend.expense.Expense;
import com.allobank.backend.payment.Payment;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BillGroup {
    private final UUID id;
    private final String name;
    private final List<String> participants;
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();

    public BillGroup(UUID id, String name, List<String> participants) {
        this.id = id;
        this.name = name;
        this.participants = List.copyOf(participants);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public List<Expense> getExpenses() {
        return List.copyOf(expenses);
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }
}
