package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.exception.CustomerNotFoundException;
import com.aicad.api.application.usecase.credit.support.InMemoryCreditApplicationRepository;
import com.aicad.api.application.usecase.credit.support.RecordingEventPublisher;
import com.aicad.api.application.usecase.credit.support.StubCustomerProfilePort;
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateCreditApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryCreditApplicationRepository repository;
    private StubCustomerProfilePort customerProfilePort;
    private RecordingEventPublisher eventPublisher;
    private CreateCreditApplicationService service;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCreditApplicationRepository();
        customerProfilePort = new StubCustomerProfilePort();
        eventPublisher = new RecordingEventPublisher();
        service = new CreateCreditApplicationService(
                repository,
                customerProfilePort,
                eventPublisher,
                CLOCK
        );
        customerId = UUID.randomUUID();
        customerProfilePort.addCustomer(customerId);
    }

    @Test
    void createsDraftApplication() {
        var view = service.create(new CreateCreditApplicationCommand(
                customerId,
                new BigDecimal("10000.00"),
                "USD",
                12,
                "Capital de trabajo"
        ));

        assertThat(view.customerId()).isEqualTo(customerId);
        assertThat(view.status()).isEqualTo(CreditApplicationStatus.DRAFT);
        assertThat(view.requestedAmount().amount()).isEqualByComparingTo("10000.00");
        assertThat(view.termMonths()).isEqualTo(12);
        assertThat(eventPublisher.publishedEvents()).isEmpty();
    }

    @Test
    void rejectsUnknownCustomer() {
        var command = new CreateCreditApplicationCommand(
                UUID.randomUUID(),
                new BigDecimal("10000.00"),
                "USD",
                12,
                "Capital de trabajo"
        );

        assertThatThrownBy(() -> service.create(command))
                .isInstanceOf(CustomerNotFoundException.class);
    }
}
