package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(UUID value) {

    public CustomerId {
        if (value == null) {
            throw new InvalidDomainValueException("CustomerId must not be null");
        }
    }

    public static CustomerId of(UUID value) {
        return new CustomerId(Objects.requireNonNull(value));
    }
}
