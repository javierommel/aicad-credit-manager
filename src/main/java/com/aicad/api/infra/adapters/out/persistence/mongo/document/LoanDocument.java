package com.aicad.api.infra.adapters.out.persistence.mongo.document;

import com.aicad.api.domain.model.credit.LoanStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document(collection = "loans")
@Getter
@Setter
public class LoanDocument {

    @Id
    private UUID id;

    private UUID applicationId;
    private UUID customerId;
    private BigDecimal principalAmount;
    private String currency;
    private BigDecimal annualInterestRate;
    private int termMonths;
    private LoanStatus status;
    private Instant disbursedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private List<InstallmentDocument> installments = new ArrayList<>();
}
