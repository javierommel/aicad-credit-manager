package com.aicad.api.infra.adapters.out.customer.mock;

import com.aicad.api.application.port.out.CustomerProfilePort;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Profile({"test", "oauth-test", "postgres-rabbit", "mongo-rabbit", "postgres-kafka", "mongo-kafka"})
public class MockCustomerProfileAdapter implements CustomerProfilePort {

    @Override
    public boolean exists(CustomerId customerId) {
        return true;
    }

    @Override
    public Optional<Money> maxCreditLimit(CustomerId customerId) {
        return Optional.empty();
    }
}
