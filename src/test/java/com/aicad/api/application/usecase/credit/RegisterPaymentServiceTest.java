package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.ApproveCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.RegisterPaymentCommand;
import com.aicad.api.application.usecase.credit.support.InMemoryCreditApplicationRepository;
import com.aicad.api.application.usecase.credit.support.InMemoryLoanRepository;
import com.aicad.api.application.usecase.credit.support.InMemoryPaymentRepository;
import com.aicad.api.application.usecase.credit.support.RecordingEventPublisher;
import com.aicad.api.application.usecase.credit.support.StubCustomerProfilePort;
import com.aicad.api.domain.event.PaymentRegisteredEvent;
import com.aicad.api.domain.model.credit.LoanStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterPaymentServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryLoanRepository loanRepository;
    private InMemoryPaymentRepository paymentRepository;
    private RecordingEventPublisher eventPublisher;
    private RegisterPaymentService service;
    private UUID loanId;

    @BeforeEach
    void setUp() {
        var applicationRepository = new InMemoryCreditApplicationRepository();
        loanRepository = new InMemoryLoanRepository();
        paymentRepository = new InMemoryPaymentRepository();
        eventPublisher = new RecordingEventPublisher();

        StubCustomerProfilePort customerProfile = new StubCustomerProfilePort();
        UUID customerId = UUID.randomUUID();
        customerProfile.addCustomer(customerId);

        CreateCreditApplicationService creator = new CreateCreditApplicationService(
                applicationRepository, customerProfile, eventPublisher, CLOCK
        );
        UUID applicationId = creator.create(new CreateCreditApplicationCommand(
                customerId, new BigDecimal("1200.00"), "USD", 12, "Personal"
        )).id();

        new SubmitCreditApplicationService(applicationRepository, eventPublisher, CLOCK).submit(applicationId);

        loanId = new ApproveCreditApplicationService(
                applicationRepository, loanRepository, eventPublisher, CLOCK
        ).approve(new ApproveCreditApplicationCommand(
                applicationId, new BigDecimal("1200.00"), "USD", BigDecimal.ZERO
        )).id();

        new DisburseLoanService(loanRepository, eventPublisher, CLOCK).disburse(loanId);
        eventPublisher.clear();

        service = new RegisterPaymentService(
                loanRepository, paymentRepository, eventPublisher, CLOCK
        );
    }

    @Test
    void registersPaymentAndMarksLoanPaidOff() {
        var installments = new GetLoanInstallmentsService(loanRepository).getByLoanId(loanId);
        BigDecimal outstanding = installments.installments().stream()
                .map(i -> i.total().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var paymentView = service.register(new RegisterPaymentCommand(
                loanId, outstanding, "USD", "PAY-REF-001"
        ));

        assertThat(paymentView.reference()).isEqualTo("PAY-REF-001");
        assertThat(new GetLoanService(loanRepository).getById(loanId).status())
                .isEqualTo(LoanStatus.PAID_OFF);
        assertThat(eventPublisher.publishedEvents())
                .anySatisfy(event -> assertThat(event).isInstanceOf(PaymentRegisteredEvent.class));
    }

    @Test
    void returnsExistingPaymentForDuplicateReference() {
        var command = new RegisterPaymentCommand(
                loanId, new BigDecimal("100.00"), "USD", "PAY-REF-002"
        );

        var first = service.register(command);
        eventPublisher.clear();
        var second = service.register(command);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(eventPublisher.publishedEvents()).isEmpty();
    }
}
