package com.aicad.api.infra.adapters.out.persistence.jpa.adapter;

import com.aicad.api.application.port.out.PaymentRepositoryPort;
import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.infra.adapters.out.persistence.jpa.mapper.PaymentJpaMapper;
import com.aicad.api.infra.adapters.out.persistence.jpa.repo.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "jpa", matchIfMissing = true)
public class PaymentJpaAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository repository;

    @Override
    public Payment save(Payment payment) {
        return PaymentJpaMapper.toDomain(repository.save(PaymentJpaMapper.toEntity(payment)));
    }

    @Override
    public Optional<Payment> findByLoanIdAndReference(UUID loanId, String reference) {
        return repository.findByLoanIdAndReference(loanId, reference).map(PaymentJpaMapper::toDomain);
    }
}
