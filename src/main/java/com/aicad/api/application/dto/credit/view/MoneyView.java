package com.aicad.api.application.dto.credit.view;

import java.math.BigDecimal;

public record MoneyView(
        BigDecimal amount,
        String currency
) {
}
