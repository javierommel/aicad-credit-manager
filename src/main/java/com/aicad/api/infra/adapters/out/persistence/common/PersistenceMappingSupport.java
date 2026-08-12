package com.aicad.api.infra.adapters.out.persistence.common;

import com.aicad.api.domain.model.credit.value.Money;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Utilidades compartidas entre mappers JPA y MongoDB (DRY, infra only).
 */
public final class PersistenceMappingSupport {

    private PersistenceMappingSupport() {
    }

    public static Money toMoney(BigDecimal amount, String currency) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Money.zero(currency);
        }
        return Money.ofPositive(amount, currency);
    }

    public static UUID deterministicInstallmentId(UUID loanId, int installmentNumber) {
        String seed = loanId + ":" + installmentNumber;
        return UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
    }
}
