package com.aicad.api.application.dto.credit.command;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterPaymentCommand(
        UUID loanId,
        BigDecimal amount,
        String currency,
        String reference
) {
}
