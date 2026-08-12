package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;

public record Term(int months) {

    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 360;

    public Term {
        if (months < MIN_MONTHS || months > MAX_MONTHS) {
            throw new InvalidDomainValueException(
                    "Term must be between " + MIN_MONTHS + " and " + MAX_MONTHS + " months");
        }
    }

    public static Term of(int months) {
        return new Term(months);
    }
}
