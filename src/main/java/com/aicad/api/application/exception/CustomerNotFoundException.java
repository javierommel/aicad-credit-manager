package com.aicad.api.application.exception;

import com.aicad.api.domain.exception.DomainException;

public class CustomerNotFoundException extends DomainException {

    public CustomerNotFoundException(String message) {
        super(message);
    }
}
