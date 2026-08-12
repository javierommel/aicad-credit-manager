package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AmortizationSchedule {

    private final List<Installment> installments;

    public AmortizationSchedule(List<Installment> installments) {
        if (installments == null || installments.isEmpty()) {
            throw new IllegalArgumentException("Amortization schedule must contain at least one installment");
        }
        this.installments = List.copyOf(installments);
    }

    public static AmortizationSchedule of(List<Installment> installments) {
        return new AmortizationSchedule(installments);
    }

    public List<Installment> installments() {
        return Collections.unmodifiableList(installments);
    }

    public Money totalOutstanding() {
        Money outstanding = Money.zero(installments.getFirst().total().currency());
        for (Installment installment : installments) {
            if (installment.status() != InstallmentStatus.PAID) {
                outstanding = outstanding.add(installment.remainingAmount());
            }
        }
        return outstanding;
    }

    public boolean isFullyPaid() {
        return installments.stream().allMatch(i -> i.status() == InstallmentStatus.PAID);
    }

    public AmortizationSchedule applyPayment(Money payment) {
        Money remaining = payment;
        List<Installment> updated = new ArrayList<>(installments.size());

        for (Installment installment : installments) {
            if (remaining.isZero()) {
                updated.add(installment);
                continue;
            }
            if (installment.status() == InstallmentStatus.PAID) {
                updated.add(installment);
                continue;
            }

            Money installmentRemaining = installment.remainingAmount();
            if (remaining.isGreaterThanOrEqual(installmentRemaining)) {
                updated.add(installment.applyPayment(installmentRemaining));
                remaining = remaining.subtract(installmentRemaining);
            } else {
                updated.add(installment.applyPayment(remaining));
                remaining = Money.zero(remaining.currency());
            }
        }

        return new AmortizationSchedule(updated);
    }
}
