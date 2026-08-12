package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.Money;

import java.time.LocalDate;
import java.util.Objects;

public class Installment {

    private final int number;
    private final LocalDate dueDate;
    private final Money principal;
    private final Money interest;
    private final Money total;
    private final InstallmentStatus status;
    private final Money paidAmount;

    private Installment(
            int number,
            LocalDate dueDate,
            Money principal,
            Money interest,
            Money total,
            InstallmentStatus status,
            Money paidAmount
    ) {
        this.number = number;
        this.dueDate = dueDate;
        this.principal = principal;
        this.interest = interest;
        this.total = total;
        this.status = status;
        this.paidAmount = paidAmount;
    }

    public static Installment scheduled(
            int number,
            LocalDate dueDate,
            Money principal,
            Money interest,
            Money total
    ) {
        return new Installment(
                number,
                dueDate,
                principal,
                interest,
                total,
                InstallmentStatus.PENDING,
                Money.zero(total.currency())
        );
    }

    public static Installment rehydrate(
            int number,
            LocalDate dueDate,
            Money principal,
            Money interest,
            Money total,
            InstallmentStatus status,
            Money paidAmount
    ) {
        return new Installment(number, dueDate, principal, interest, total, status, paidAmount);
    }

    public Installment applyPayment(Money payment) {
        Objects.requireNonNull(payment, "payment must not be null");
        if (!payment.currency().equals(total.currency())) {
            throw new IllegalArgumentException("Payment currency must match installment currency");
        }
        if (status == InstallmentStatus.PAID) {
            return this;
        }

        Money newPaidAmount = paidAmount.add(payment);
        InstallmentStatus newStatus = newPaidAmount.isGreaterThanOrEqual(total)
                ? InstallmentStatus.PAID
                : InstallmentStatus.PENDING;

        return new Installment(number, dueDate, principal, interest, total, newStatus, newPaidAmount);
    }

    public Money remainingAmount() {
        if (status == InstallmentStatus.PAID) {
            return Money.zero(total.currency());
        }
        return total.subtract(paidAmount);
    }

    public int number() {
        return number;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public Money principal() {
        return principal;
    }

    public Money interest() {
        return interest;
    }

    public Money total() {
        return total;
    }

    public InstallmentStatus status() {
        return status;
    }

    public Money paidAmount() {
        return paidAmount;
    }
}
