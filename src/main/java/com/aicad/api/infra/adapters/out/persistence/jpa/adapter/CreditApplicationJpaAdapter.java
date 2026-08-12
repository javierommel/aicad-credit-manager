package com.aicad.api.infra.adapters.out.persistence.jpa.adapter;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.infra.adapters.out.persistence.jpa.mapper.CreditApplicationJpaMapper;
import com.aicad.api.infra.adapters.out.persistence.jpa.repo.CreditApplicationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "jpa", matchIfMissing = true)
public class CreditApplicationJpaAdapter implements CreditApplicationRepositoryPort {

    private final CreditApplicationJpaRepository repository;

    @Override
    public CreditApplication save(CreditApplication application) {
        return CreditApplicationJpaMapper.toDomain(
                repository.save(CreditApplicationJpaMapper.toEntity(application))
        );
    }

    @Override
    public Optional<CreditApplication> findById(UUID id) {
        return repository.findById(id).map(CreditApplicationJpaMapper::toDomain);
    }
}
