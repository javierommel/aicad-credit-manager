package com.aicad.api.application.usecase.credit.support;

import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.domain.model.credit.Loan;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryLoanRepository implements LoanRepositoryPort {

    private final Map<UUID, Loan> store = new HashMap<>();

    @Override
    public Loan save(Loan loan) {
        store.put(loan.id(), loan);
        return loan;
    }

    @Override
    public Optional<Loan> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }
}
