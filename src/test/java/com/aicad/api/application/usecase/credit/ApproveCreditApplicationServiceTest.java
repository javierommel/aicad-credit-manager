package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.ApproveCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.usecase.credit.support.InMemoryCreditApplicationRepository;
import com.aicad.api.application.usecase.credit.support.InMemoryLoanRepository;
import com.aicad.api.application.usecase.credit.support.RecordingEventPublisher;
import com.aicad.api.application.usecase.credit.support.StubCustomerProfilePort;
import com.aicad.api.domain.event.CreditApplicationApprovedEvent;
import com.aicad.api.domain.event.LoanCreatedEvent;
import com.aicad.api.domain.model.credit.LoanStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ApproveCreditApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryCreditApplicationRepository applicationRepository;
    private InMemoryLoanRepository loanRepository;
    private RecordingEventPublisher eventPublisher;
    private ApproveCreditApplicationService service;
    private UUID applicationId;

    @BeforeEach
    void setUp() {
        applicationRepository = new InMemoryCreditApplicationRepository();
        loanRepository = new InMemoryLoanRepository();
        eventPublisher = new RecordingEventPublisher();

        StubCustomerProfilePort customerProfile = new StubCustomerProfilePort();
        UUID customerId = UUID.randomUUID();
        customerProfile.addCustomer(customerId);

        CreateCreditApplicationService creator = new CreateCreditApplicationService(
                applicationRepository, customerProfile, eventPublisher, CLOCK
        );
        applicationId = creator.create(new CreateCreditApplicationCommand(
                customerId, new BigDecimal("10000.00"), "USD", 12, "Capital de trabajo"
        )).id();

        new SubmitCreditApplicationService(applicationRepository, eventPublisher, CLOCK)
                .submit(applicationId);
        eventPublisher.clear();

        service = new ApproveCreditApplicationService(
                applicationRepository, loanRepository, eventPublisher, CLOCK
        );
    }

    @Test
    void approvesApplicationAndCreatesLoan() {
        var loanView = service.approve(new ApproveCreditApplicationCommand(
                applicationId,
                new BigDecimal("10000.00"),
                "USD",
                new BigDecimal("0.12")
        ));

        assertThat(loanView.applicationId()).isEqualTo(applicationId);
        assertThat(loanView.status()).isEqualTo(LoanStatus.PENDING_DISBURSEMENT);
        assertThat(loanView.termMonths()).isEqualTo(12);
        assertThat(eventPublisher.publishedEvents())
                .hasSize(2)
                .anySatisfy(event -> assertThat(event).isInstanceOf(CreditApplicationApprovedEvent.class))
                .anySatisfy(event -> assertThat(event).isInstanceOf(LoanCreatedEvent.class));
    }
}
