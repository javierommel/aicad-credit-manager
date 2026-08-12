package com.aicad.api.application.port.out;

import com.aicad.api.domain.model.credit.Loan;

import java.util.Optional;
import java.util.UUID;

public interface LoanRepositoryPort {

    Loan save(Loan loan);

    Optional<Loan> findById(UUID id);
}
