package com.aicad.api.application.dto.credit.view;

import java.time.Instant;
import java.util.UUID;

public record PaymentView(
        UUID id,
        UUID loanId,
        MoneyView amount,
        String reference,
        Instant appliedAt
) {
}
