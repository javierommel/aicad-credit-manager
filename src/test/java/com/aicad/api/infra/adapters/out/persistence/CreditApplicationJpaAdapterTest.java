package com.aicad.api.infra.adapters.out.persistence;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.jpa.adapter.CreditApplicationJpaAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(CreditApplicationJpaAdapter.class)
@ActiveProfiles("test")
class CreditApplicationJpaAdapterTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Autowired
    private CreditApplicationRepositoryPort repository;

    @Test
    void savesAndLoadsCreditApplication() {
        UUID customerId = UUID.randomUUID();
        CreditApplication application = CreditApplication.create(
                CustomerId.of(customerId),
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                Term.of(24),
                "Renovación de vivienda",
                NOW
        );

        CreditApplication saved = repository.save(application);
        CreditApplication loaded = repository.findById(saved.id()).orElseThrow();

        assertThat(loaded.customerId().value()).isEqualTo(customerId);
        assertThat(loaded.requestedAmount().amount()).isEqualByComparingTo("7500.00");
        assertThat(loaded.status()).isEqualTo(CreditApplicationStatus.DRAFT);
        assertThat(loaded.purpose()).isEqualTo("Renovación de vivienda");
    }
}
