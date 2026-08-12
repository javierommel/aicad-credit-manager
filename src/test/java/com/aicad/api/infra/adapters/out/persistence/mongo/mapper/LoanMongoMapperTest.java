package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoanMongoMapperTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Test
    void mapsLoanWithInstallmentsToDocumentAndBack() {
        CreditApplication application = approvedApplication();
        Loan loan = Loan.createFromApprovedApplication(
                application,
                Money.ofPositive(new BigDecimal("6000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.15")),
                LocalDate.of(2026, 9, 1),
                NOW
        );

        var document = LoanMongoMapper.toDocument(loan);
        Loan restored = LoanMongoMapper.toDomain(document);

        assertThat(restored.id()).isEqualTo(loan.id());
        assertThat(restored.schedule().installments()).hasSize(18);
        assertThat(restored.principal().amount()).isEqualByComparingTo("6000.00");
    }

    private CreditApplication approvedApplication() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("6000.00"), "USD"),
                Term.of(18),
                "Viaje",
                NOW
        );
        application.submit(NOW);
        application.markUnderReview(NOW);
        application.approve(
                Money.ofPositive(new BigDecimal("6000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.15")),
                NOW
        );
        return application;
    }
}
