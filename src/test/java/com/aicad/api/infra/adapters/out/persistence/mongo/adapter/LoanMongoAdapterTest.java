package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.LoanDocument;
import com.aicad.api.infra.adapters.out.persistence.mongo.mapper.LoanMongoMapper;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.LoanMongoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanMongoAdapterTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Mock
    private LoanMongoRepository repository;

    @InjectMocks
    private LoanMongoAdapter adapter;

    @Test
    void saveUpdatesExistingLoanDocument() {
        Loan loan = sampleLoan();
        LoanDocument existing = LoanMongoMapper.toDocument(loan);
        when(repository.findById(loan.id())).thenReturn(Optional.of(existing));
        when(repository.save(any(LoanDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = adapter.save(loan);

        assertThat(saved.id()).isEqualTo(loan.id());
        assertThat(saved.schedule().installments()).hasSize(12);
    }

    private Loan sampleLoan() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("4000.00"), "USD"),
                Term.of(12),
                "Equipo",
                NOW
        );
        application.submit(NOW);
        application.markUnderReview(NOW);
        application.approve(
                Money.ofPositive(new BigDecimal("4000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                NOW
        );
        return Loan.createFromApprovedApplication(
                application,
                Money.ofPositive(new BigDecimal("4000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                LocalDate.of(2026, 10, 1),
                NOW
        );
    }
}
