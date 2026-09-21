package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerIdTest {

    @Test
    void rejectsNullValue() {
        assertThatThrownBy(() -> new CustomerId(null))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void wrapsCustomerUuid() {
        var customerId = CustomerId.of(java.util.UUID.randomUUID());

        assertThat(customerId.value()).isNotNull();
    }
}
