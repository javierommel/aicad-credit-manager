package com.aicad.api.application.port.out;

import com.aicad.api.domain.model.credit.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepositoryPort {

    Payment save(Payment payment);

    Optional<Payment> findByLoanIdAndReference(UUID loanId, String reference);
}
