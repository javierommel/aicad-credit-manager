package com.aicad.api.infra.adapters.out.persistence.mongo.document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Document(collection = "payments")
@Getter
@Setter
public class PaymentDocument {

    @Id
    private UUID id;

    private UUID loanId;
    private BigDecimal amount;
    private String currency;
    private String reference;
    private Instant appliedAt;
}
