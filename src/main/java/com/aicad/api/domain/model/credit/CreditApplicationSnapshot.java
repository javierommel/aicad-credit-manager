package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;

import java.time.Instant;
import java.util.UUID;

/**
 * Estado persistido de {@link CreditApplication} para rehidratación desde adaptadores.
 */
public record CreditApplicationSnapshot(
        UUID id,
        CustomerId customerId,
        Money requestedAmount,
        Term term,
        String purpose,
        CreditApplicationStatus status,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt
) {
}
