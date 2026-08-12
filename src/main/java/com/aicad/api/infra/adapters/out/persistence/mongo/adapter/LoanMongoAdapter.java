package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.LoanDocument;
import com.aicad.api.infra.adapters.out.persistence.mongo.mapper.LoanMongoMapper;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.LoanMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "mongo")
public class LoanMongoAdapter implements LoanRepositoryPort {

    private final LoanMongoRepository repository;

    @Override
    public Loan save(Loan loan) {
        LoanDocument document = repository.findById(loan.id())
                .map(existing -> {
                    LoanMongoMapper.updateDocument(existing, loan);
                    return existing;
                })
                .orElseGet(() -> LoanMongoMapper.toDocument(loan));
        return LoanMongoMapper.toDomain(repository.save(document));
    }

    @Override
    public Optional<Loan> findById(UUID id) {
        return repository.findById(id).map(LoanMongoMapper::toDomain);
    }
}
