package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.PaymentDocument;
import com.aicad.api.infra.adapters.out.persistence.mongo.mapper.PaymentMongoMapper;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.PaymentMongoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentMongoAdapterTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-06T15:00:00Z"), ZoneOffset.UTC);

    @Mock
    private PaymentMongoRepository repository;

    @InjectMocks
    private PaymentMongoAdapter adapter;

    @Test
    void findByLoanIdAndReferenceReturnsMappedPayment() {
        UUID loanId = UUID.randomUUID();
        Payment payment = Payment.register(loanId, Money.ofPositive(new BigDecimal("100.00"), "USD"), "PAY-42", CLOCK);
        PaymentDocument document = PaymentMongoMapper.toDocument(payment);
        when(repository.findByLoanIdAndReference(loanId, "PAY-42")).thenReturn(Optional.of(document));

        Payment found = adapter.findByLoanIdAndReference(loanId, "PAY-42").orElseThrow();

        assertThat(found.reference()).isEqualTo("PAY-42");
    }

    @Test
    void savePersistsPaymentDocument() {
        UUID loanId = UUID.randomUUID();
        Payment payment = Payment.register(loanId, Money.ofPositive(new BigDecimal("100.00"), "USD"), "PAY-43", CLOCK);
        when(repository.save(any(PaymentDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment saved = adapter.save(payment);

        assertThat(saved.amount().amount()).isEqualByComparingTo("100.00");
    }
}
