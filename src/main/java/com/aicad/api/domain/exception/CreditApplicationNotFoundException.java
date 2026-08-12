package com.aicad.api.domain.exception;

import java.util.UUID;

public class CreditApplicationNotFoundException extends DomainException {

    public CreditApplicationNotFoundException(UUID applicationId) {
        super("Credit application not found: " + applicationId);
    }
}
