package com.aicad.api.application.dto.credit.command;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCreditApplicationCommand(
        UUID customerId,
        BigDecimal requestedAmount,
        String currency,
        int termMonths,
        String purpose
) {
}
