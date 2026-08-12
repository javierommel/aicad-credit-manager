package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.RejectCreditApplicationCommand;
import com.aicad.api.application.usecase.credit.support.InMemoryCreditApplicationRepository;
import com.aicad.api.application.usecase.credit.support.RecordingEventPublisher;
import com.aicad.api.application.usecase.credit.support.StubCustomerProfilePort;
import com.aicad.api.domain.event.CreditApplicationRejectedEvent;
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RejectCreditApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryCreditApplicationRepository repository;
    private RecordingEventPublisher eventPublisher;
    private RejectCreditApplicationService service;
    private UUID applicationId;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCreditApplicationRepository();
        eventPublisher = new RecordingEventPublisher();
        service = new RejectCreditApplicationService(repository, eventPublisher, CLOCK);

        StubCustomerProfilePort customerProfile = new StubCustomerProfilePort();
        UUID customerId = UUID.randomUUID();
        customerProfile.addCustomer(customerId);

        CreateCreditApplicationService creator = new CreateCreditApplicationService(
                repository, customerProfile, eventPublisher, CLOCK
        );
        applicationId = creator.create(new CreateCreditApplicationCommand(
                customerId, new BigDecimal("3000.00"), "USD", 6, "Educación"
        )).id();

        new SubmitCreditApplicationService(repository, eventPublisher, CLOCK).submit(applicationId);
        eventPublisher.clear();
    }

    @Test
    void rejectsApplicationWithReason() {
        var view = service.reject(new RejectCreditApplicationCommand(
                applicationId, "Insufficient income"
        ));

        assertThat(view.status()).isEqualTo(CreditApplicationStatus.REJECTED);
        assertThat(view.rejectionReason()).isEqualTo("Insufficient income");
        assertThat(eventPublisher.publishedEvents())
                .singleElement()
                .isInstanceOf(CreditApplicationRejectedEvent.class);
    }
}
