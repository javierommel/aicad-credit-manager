package com.aicad.api.application.usecase.credit.support;

import com.aicad.api.application.port.out.CustomerProfilePort;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class StubCustomerProfilePort implements CustomerProfilePort {

    private final Set<UUID> existingCustomers = new HashSet<>();

    public void addCustomer(UUID customerId) {
        existingCustomers.add(customerId);
    }

    @Override
    public boolean exists(CustomerId customerId) {
        return existingCustomers.contains(customerId.value());
    }

    @Override
    public Optional<Money> maxCreditLimit(CustomerId customerId) {
        return Optional.empty();
    }
}
