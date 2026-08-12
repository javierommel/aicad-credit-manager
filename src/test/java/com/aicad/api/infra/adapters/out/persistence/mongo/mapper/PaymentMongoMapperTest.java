package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentMongoMapperTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-06T15:00:00Z"), ZoneOffset.UTC);

    @Test
    void mapsPaymentToDocumentAndBack() {
        UUID loanId = UUID.randomUUID();
        Payment payment = Payment.register(loanId, Money.ofPositive(new BigDecimal("250.00"), "USD"), "REF-99", CLOCK);

        var document = PaymentMongoMapper.toDocument(payment);
        Payment restored = PaymentMongoMapper.toDomain(document);

        assertThat(restored.id()).isEqualTo(payment.id());
        assertThat(restored.loanId()).isEqualTo(loanId);
        assertThat(restored.reference()).isEqualTo("REF-99");
        assertThat(restored.amount().amount()).isEqualByComparingTo("250.00");
    }
}
