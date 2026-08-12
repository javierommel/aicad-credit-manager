package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.infra.adapters.out.persistence.mongo.mapper.CreditApplicationMongoMapper;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.CreditApplicationMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "mongo")
public class CreditApplicationMongoAdapter implements CreditApplicationRepositoryPort {

    private final CreditApplicationMongoRepository repository;

    @Override
    public CreditApplication save(CreditApplication application) {
        return CreditApplicationMongoMapper.toDomain(
                repository.save(CreditApplicationMongoMapper.toDocument(application))
        );
    }

    @Override
    public Optional<CreditApplication> findById(UUID id) {
        return repository.findById(id).map(CreditApplicationMongoMapper::toDomain);
    }
}
