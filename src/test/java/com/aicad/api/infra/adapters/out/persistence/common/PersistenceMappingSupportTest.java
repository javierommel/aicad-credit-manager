package com.aicad.api.infra.adapters.out.persistence.common;

import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PersistenceMappingSupportTest {

    @Test
    void toMoneyReturnsZeroForNonPositiveAmount() {
        Money zero = PersistenceMappingSupport.toMoney(BigDecimal.ZERO, "USD");

        assertThat(zero.isZero()).isTrue();
        assertThat(zero.currency()).isEqualTo("USD");
    }

    @Test
    void toMoneyReturnsPositiveMoneyForAmountAboveZero() {
        Money money = PersistenceMappingSupport.toMoney(new BigDecimal("150.00"), "USD");

        assertThat(money.amount()).isEqualByComparingTo("150.00");
    }

    @Test
    void deterministicInstallmentIdIsStable() {
        UUID loanId = UUID.randomUUID();
        String seed = loanId + ":3";

        UUID expected = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));

        assertThat(PersistenceMappingSupport.deterministicInstallmentId(loanId, 3)).isEqualTo(expected);
    }
}
