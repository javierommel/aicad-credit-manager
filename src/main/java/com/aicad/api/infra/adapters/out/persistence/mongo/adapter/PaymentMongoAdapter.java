package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.application.port.out.PaymentRepositoryPort;
import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.infra.adapters.out.persistence.mongo.mapper.PaymentMongoMapper;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.PaymentMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "mongo")
public class PaymentMongoAdapter implements PaymentRepositoryPort {

    private final PaymentMongoRepository repository;

    @Override
    public Payment save(Payment payment) {
        return PaymentMongoMapper.toDomain(repository.save(PaymentMongoMapper.toDocument(payment)));
    }

    @Override
    public Optional<Payment> findByLoanIdAndReference(UUID loanId, String reference) {
        return repository.findByLoanIdAndReference(loanId, reference).map(PaymentMongoMapper::toDomain);
    }
}
