package com.aicad.api.application.support;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.domain.exception.CreditApplicationNotFoundException;
import com.aicad.api.domain.exception.LoanNotFoundException;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Loan;

import java.util.UUID;

public final class CreditAggregateLoader {

    private CreditAggregateLoader() {
    }

    public static CreditApplication loadApplication(
            CreditApplicationRepositoryPort repository,
            UUID applicationId
    ) {
        return repository.findById(applicationId)
                .orElseThrow(() -> new CreditApplicationNotFoundException(applicationId));
    }

    public static Loan loadLoan(LoanRepositoryPort repository, UUID loanId) {
        return repository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
    }
}
