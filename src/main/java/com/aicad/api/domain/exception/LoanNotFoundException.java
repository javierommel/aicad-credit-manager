package com.aicad.api.domain.exception;

import java.util.UUID;

public class LoanNotFoundException extends DomainException {

    public LoanNotFoundException(UUID loanId) {
        super("Loan not found: " + loanId);
    }
}
