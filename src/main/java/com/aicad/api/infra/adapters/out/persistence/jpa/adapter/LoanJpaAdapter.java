package com.aicad.api.infra.adapters.out.persistence.jpa.adapter;

import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.LoanEntity;
import com.aicad.api.infra.adapters.out.persistence.jpa.mapper.LoanJpaMapper;
import com.aicad.api.infra.adapters.out.persistence.jpa.repo.LoanJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "jpa", matchIfMissing = true)
public class LoanJpaAdapter implements LoanRepositoryPort {

    private final LoanJpaRepository repository;

    @Override
    public Loan save(Loan loan) {
        LoanEntity entity = repository.findById(loan.id())
                .map(existing -> {
                    LoanJpaMapper.updateEntity(existing, loan);
                    return existing;
                })
                .orElseGet(() -> LoanJpaMapper.toEntity(loan));
        return LoanJpaMapper.toDomain(repository.save(entity));
    }

    @Override
    public Optional<Loan> findById(UUID id) {
        return repository.findById(id).map(LoanJpaMapper::toDomain);
    }
}
