package com.aicad.api.infra.adapters.out.persistence.mongo.document;

import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Document(collection = "credit_applications")
@Getter
@Setter
public class CreditApplicationDocument {

    @Id
    private UUID id;

    private UUID customerId;
    private BigDecimal requestedAmount;
    private String currency;
    private int termMonths;
    private String purpose;
    private CreditApplicationStatus status;
    private String rejectionReason;
    private Instant createdAt;
    private Instant updatedAt;
}
