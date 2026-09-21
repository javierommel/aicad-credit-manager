package com.aicad.api.infra.adapters.out.event.common;

import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.domain.event.PaymentRegisteredEvent;
import com.aicad.api.domain.model.credit.value.Money;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventSerializerTest {

    private DomainEventSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new DomainEventSerializer(new ObjectMapper().registerModule(new JavaTimeModule()));
    }

    @Test
    void serializesDomainEventWithEnvelope() throws Exception {
        UUID applicationId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, UUID.randomUUID());

        String json = serializer.serialize(event);

        assertThat(json)
                .contains("CreditApplicationSubmittedEvent")
                .contains("eventId")
                .contains(applicationId.toString());
    }

    @Test
    void resolvesPartitionKeyFromApplicationId() {
        UUID applicationId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, UUID.randomUUID());

        assertThat(serializer.resolvePartitionKey(event)).isEqualTo(applicationId.toString());
    }

    @Test
    void resolvesPartitionKeyFromLoanIdWhenApplicationIdIsAbsent() {
        UUID loanId = UUID.randomUUID();
        var event = new PaymentRegisteredEvent(
                UUID.randomUUID(),
                loanId,
                Money.ofPositive(new BigDecimal("100.00"), "USD"),
                "PAY-001"
        );

        assertThat(serializer.resolvePartitionKey(event)).isEqualTo(loanId.toString());
    }

    @Test
    void resolvesPartitionKeyFromCustomerIdWhenHigherPriorityAccessorsAreAbsent() {
        UUID customerId = UUID.randomUUID();
        record CustomerOnlyEvent(UUID customerId) {
        }

        assertThat(serializer.resolvePartitionKey(new CustomerOnlyEvent(customerId)))
                .isEqualTo(customerId.toString());
    }

    @Test
    void resolvesPartitionKeyFromPaymentIdWhenHigherPriorityAccessorsAreAbsent() {
        UUID paymentId = UUID.randomUUID();
        record PaymentOnlyEvent(UUID paymentId) {
        }

        assertThat(serializer.resolvePartitionKey(new PaymentOnlyEvent(paymentId)))
                .isEqualTo(paymentId.toString());
    }

    @Test
    void skipsNullAccessorValuesBeforeTryingNextAccessor() {
        UUID loanId = UUID.randomUUID();
        record NullApplicationIdEvent(UUID applicationId, UUID loanId) {
        }

        assertThat(serializer.resolvePartitionKey(new NullApplicationIdEvent(null, loanId)))
                .isEqualTo(loanId.toString());
    }

    @Test
    void generatesPartitionKeyWhenNoKnownAccessorExists() {
        assertThat(serializer.resolvePartitionKey(new Object())).matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        );
    }
}
