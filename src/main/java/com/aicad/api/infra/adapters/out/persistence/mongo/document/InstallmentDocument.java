package com.aicad.api.infra.adapters.out.persistence.mongo.document;

import com.aicad.api.domain.model.credit.InstallmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class InstallmentDocument {

    private UUID id;
    private int number;
    private LocalDate dueDate;
    private BigDecimal principalAmount;
    private BigDecimal interestAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private InstallmentStatus status;
}
