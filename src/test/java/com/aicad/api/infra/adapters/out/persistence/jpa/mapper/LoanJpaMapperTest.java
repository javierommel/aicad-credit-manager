package com.aicad.api.infra.adapters.out.persistence.jpa.mapper;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.LoanStatus;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.LoanEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoanJpaMapperTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Test
    void mapsLoanWithInstallmentsToEntityAndBack() {
        Loan loan = pendingLoan();

        LoanEntity entity = LoanJpaMapper.toEntity(loan);
        Loan restored = LoanJpaMapper.toDomain(entity);

        assertThat(restored.id()).isEqualTo(loan.id());
        assertThat(restored.schedule().installments()).hasSize(12);
        assertThat(restored.principal().amount()).isEqualByComparingTo("10000.00");
        assertThat(restored.status()).isEqualTo(LoanStatus.PENDING_DISBURSEMENT);
    }

    @Test
    void updatesExistingEntityFromDomain() {
        Loan loan = pendingLoan();
        LoanEntity entity = LoanJpaMapper.toEntity(loan);
        loan.disburse(NOW);

        LoanJpaMapper.updateEntity(entity, loan);

        assertThat(entity.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(entity.getDisbursedAt()).isEqualTo(NOW);
        assertThat(entity.getInstallments()).hasSize(12);
    }

    private Loan pendingLoan() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                Term.of(12),
                "Capital de trabajo",
                NOW
        );
        application.submit(NOW);
        application.approve(
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                NOW
        );
        return Loan.createFromApprovedApplication(
                application,
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                LocalDate.of(2026, 8, 1),
                NOW
        );
    }
}
