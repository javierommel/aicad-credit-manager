package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;

import java.time.Instant;
import java.util.UUID;

/**
 * Estado persistido de {@link Loan} para rehidratación desde adaptadores.
 */
public record LoanSnapshot(
        UUID id,
        UUID applicationId,
        CustomerId customerId,
        Money principal,
        InterestRate annualInterestRate,
        int termMonths,
        LoanStatus status,
        AmortizationSchedule schedule,
        Instant disbursedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
