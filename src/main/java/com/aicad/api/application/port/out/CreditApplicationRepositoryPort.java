package com.aicad.api.application.port.out;

import com.aicad.api.domain.model.credit.CreditApplication;

import java.util.Optional;
import java.util.UUID;

public interface CreditApplicationRepositoryPort {

    CreditApplication save(CreditApplication application);

    Optional<CreditApplication> findById(UUID id);
}
