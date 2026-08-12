package com.aicad.api.application.usecase.credit.support;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.domain.model.credit.CreditApplication;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCreditApplicationRepository implements CreditApplicationRepositoryPort {

    private final Map<UUID, CreditApplication> store = new HashMap<>();

    @Override
    public CreditApplication save(CreditApplication application) {
        store.put(application.id(), application);
        return application;
    }

    @Override
    public Optional<CreditApplication> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }
}
