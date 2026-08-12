package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.Money;

public record PaymentAllocation(int installmentNumber, Money amount) {
}
