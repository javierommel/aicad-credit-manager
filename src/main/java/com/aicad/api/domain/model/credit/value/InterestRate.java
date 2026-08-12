package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record InterestRate(BigDecimal annualRate) {

    private static final int SCALE = 6;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public InterestRate {
        Objects.requireNonNull(annualRate, "annualRate must not be null");
        if (annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidDomainValueException("Interest rate must not be negative");
        }
        annualRate = annualRate.setScale(SCALE, ROUNDING);
    }

    public static InterestRate of(BigDecimal annualRate) {
        return new InterestRate(annualRate);
    }

    public BigDecimal monthlyRate() {
        return annualRate.divide(BigDecimal.valueOf(12), SCALE, ROUNDING);
    }
}
