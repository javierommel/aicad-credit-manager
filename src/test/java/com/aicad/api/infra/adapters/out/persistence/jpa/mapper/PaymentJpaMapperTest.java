package com.aicad.api.infra.adapters.out.persistence.jpa.mapper;

import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentJpaMapperTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-06T15:00:00Z"), ZoneOffset.UTC);

    @Test
    void mapsPaymentToEntityAndBack() {
        UUID loanId = UUID.randomUUID();
        Payment payment = Payment.register(loanId, Money.ofPositive(new BigDecimal("250.00"), "USD"), "REF-99", CLOCK);

        var entity = PaymentJpaMapper.toEntity(payment);
        Payment restored = PaymentJpaMapper.toDomain(entity);

        assertThat(entity.getId()).isEqualTo(payment.id());
        assertThat(entity.getLoanId()).isEqualTo(loanId);
        assertThat(entity.getReference()).isEqualTo("REF-99");
        assertThat(restored.id()).isEqualTo(payment.id());
        assertThat(restored.amount().amount()).isEqualByComparingTo("250.00");
    }
}
