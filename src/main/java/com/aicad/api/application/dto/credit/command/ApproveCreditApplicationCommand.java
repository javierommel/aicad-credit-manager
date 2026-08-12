package com.aicad.api.application.dto.credit.command;

import java.math.BigDecimal;
import java.util.UUID;

public record ApproveCreditApplicationCommand(
        UUID applicationId,
        BigDecimal approvedAmount,
        String currency,
        BigDecimal annualInterestRate
) {
}
