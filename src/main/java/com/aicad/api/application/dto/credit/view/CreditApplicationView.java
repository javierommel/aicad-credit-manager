package com.aicad.api.application.dto.credit.view;

import com.aicad.api.domain.model.credit.CreditApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record CreditApplicationView(
        UUID id,
        UUID customerId,
        MoneyView requestedAmount,
        int termMonths,
        String purpose,
        CreditApplicationStatus status,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt
) {
}
