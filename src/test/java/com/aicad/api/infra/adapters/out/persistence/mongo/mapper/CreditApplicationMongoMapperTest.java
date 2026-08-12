package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CreditApplicationMongoMapperTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Test
    void mapsCreditApplicationToDocumentAndBack() {
        UUID customerId = UUID.randomUUID();
        CreditApplication application = CreditApplication.create(
                CustomerId.of(customerId),
                Money.ofPositive(new BigDecimal("5000.00"), "USD"),
                Term.of(12),
                "Educación",
                NOW
        );
        application.submit(NOW);

        var document = CreditApplicationMongoMapper.toDocument(application);
        CreditApplication restored = CreditApplicationMongoMapper.toDomain(document);

        assertThat(restored.id()).isEqualTo(application.id());
        assertThat(restored.customerId().value()).isEqualTo(customerId);
        assertThat(restored.status()).isEqualTo(CreditApplicationStatus.SUBMITTED);
        assertThat(restored.requestedAmount().amount()).isEqualByComparingTo("5000.00");
    }
}
