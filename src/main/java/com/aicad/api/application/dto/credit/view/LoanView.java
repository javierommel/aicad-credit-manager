package com.aicad.api.application.dto.credit.view;

import com.aicad.api.domain.model.credit.LoanStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LoanView(
        UUID id,
        UUID applicationId,
        UUID customerId,
        MoneyView principal,
        BigDecimal annualInterestRate,
        int termMonths,
        LoanStatus status,
        Instant disbursedAt,
        Instant createdAt
) {
}
