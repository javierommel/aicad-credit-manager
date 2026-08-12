package com.aicad.api.domain.exception;

import com.aicad.api.domain.model.credit.LoanStatus;

public class InvalidLoanStateException extends DomainException {

    public InvalidLoanStateException(LoanStatus current, String action) {
        super("Cannot " + action + " loan in status " + current);
    }
}
