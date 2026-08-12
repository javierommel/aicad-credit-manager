package com.aicad.api.application.usecase.credit.support;

import com.aicad.api.application.port.out.PaymentRepositoryPort;
import com.aicad.api.domain.model.credit.Payment;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryPaymentRepository implements PaymentRepositoryPort {

    private final Map<String, Payment> store = new HashMap<>();

    @Override
    public Payment save(Payment payment) {
        store.put(key(payment.loanId(), payment.reference()), payment);
        return payment;
    }

    @Override
    public Optional<Payment> findByLoanIdAndReference(UUID loanId, String reference) {
        return Optional.ofNullable(store.get(key(loanId, reference)));
    }

    private static String key(UUID loanId, String reference) {
        return loanId + ":" + reference;
    }
}
