package com.aicad.api.application.dto.credit.view;

import com.aicad.api.domain.model.credit.InstallmentStatus;

import java.time.LocalDate;

public record InstallmentView(
        int number,
        LocalDate dueDate,
        MoneyView principal,
        MoneyView interest,
        MoneyView total,
        InstallmentStatus status
) {
}
