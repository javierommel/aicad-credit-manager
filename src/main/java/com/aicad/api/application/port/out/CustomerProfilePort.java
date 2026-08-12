package com.aicad.api.application.port.out;

import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;

import java.util.Optional;

public interface CustomerProfilePort {

    boolean exists(CustomerId customerId);

    Optional<Money> maxCreditLimit(CustomerId customerId);
}
