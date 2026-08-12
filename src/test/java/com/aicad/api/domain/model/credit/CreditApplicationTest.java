package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.CreditApplicationApprovedEvent;
import com.aicad.api.domain.event.CreditApplicationRejectedEvent;
import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.domain.exception.InvalidCreditApplicationStateException;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreditApplicationTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Test
    void createsDraftApplication() {
        CreditApplication application = createApplication();

        assertThat(application.status()).isEqualTo(CreditApplicationStatus.DRAFT);
        assertThat(application.pullDomainEvents()).isEmpty();
    }

    @Test
    void submitsFromDraft() {
        CreditApplication application = createApplication();

        application.submit(NOW);

        assertThat(application.status()).isEqualTo(CreditApplicationStatus.SUBMITTED);
        assertThat(application.pullDomainEvents())
                .singleElement()
                .isInstanceOf(CreditApplicationSubmittedEvent.class);
    }

    @Test
    void approvesFromSubmitted() {
        CreditApplication application = submittedApplication();
        Money approvedAmount = Money.ofPositive(new BigDecimal("8000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.15"));

        application.approve(approvedAmount, rate, NOW);

        assertThat(application.status()).isEqualTo(CreditApplicationStatus.APPROVED);
        assertThat(application.isApproved()).isTrue();
        assertThat(application.pullDomainEvents())
                .singleElement()
                .isInstanceOf(CreditApplicationApprovedEvent.class);
    }

    @Test
    void rejectsFromUnderReviewWithReason() {
        CreditApplication application = submittedApplication();
        application.markUnderReview(NOW);

        application.reject("Insufficient income", NOW);

        assertThat(application.status()).isEqualTo(CreditApplicationStatus.REJECTED);
        assertThat(application.rejectionReason()).contains("Insufficient income");
        assertThat(application.pullDomainEvents())
                .singleElement()
                .isInstanceOf(CreditApplicationRejectedEvent.class);
    }

    @Test
    void rejectsBlankReason() {
        CreditApplication application = submittedApplication();

        assertThatThrownBy(() -> application.reject("  ", NOW))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void cannotApproveFromDraft() {
        CreditApplication application = createApplication();
        Money approvedAmount = Money.ofPositive(new BigDecimal("5000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.12"));

        assertThatThrownBy(() -> application.approve(approvedAmount, rate, NOW))
                .isInstanceOf(InvalidCreditApplicationStateException.class);
    }

    @Test
    void cannotApproveTwice() {
        CreditApplication application = submittedApplication();
        Money approvedAmount = Money.ofPositive(new BigDecimal("8000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.15"));
        application.approve(approvedAmount, rate, NOW);
        application.pullDomainEvents();

        assertThatThrownBy(() -> application.approve(approvedAmount, rate, NOW))
                .isInstanceOf(InvalidCreditApplicationStateException.class);
    }

    @Test
    void rejectsBlankPurposeOnCreate() {
        var customerId = CustomerId.of(UUID.randomUUID());
        var requestedAmount = Money.ofPositive(new BigDecimal("5000.00"), "USD");
        var term = Term.of(12);

        assertThatThrownBy(() -> CreditApplication.create(customerId, requestedAmount, term, "   ", NOW))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    private CreditApplication createApplication() {
        return CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                Term.of(12),
                "Capital de trabajo",
                NOW
        );
    }

    private CreditApplication submittedApplication() {
        CreditApplication application = createApplication();
        application.submit(NOW);
        application.pullDomainEvents();
        return application;
    }
}
