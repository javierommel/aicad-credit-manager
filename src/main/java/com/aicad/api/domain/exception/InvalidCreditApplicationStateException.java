package com.aicad.api.domain.exception;

import com.aicad.api.domain.model.credit.CreditApplicationStatus;

public class InvalidCreditApplicationStateException extends DomainException {

    public InvalidCreditApplicationStateException(CreditApplicationStatus current, String action) {
        super("Cannot " + action + " credit application in status " + current);
    }
}
