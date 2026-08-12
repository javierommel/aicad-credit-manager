package com.aicad.api.infra.adapters.out.persistence.jpa.mapper;

import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.PaymentEntity;

import java.util.List;

public final class PaymentJpaMapper {

    private PaymentJpaMapper() {
    }

    public static PaymentEntity toEntity(Payment domain) {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(domain.id());
        entity.setLoanId(domain.loanId());
        entity.setAmount(domain.amount().amount());
        entity.setCurrency(domain.amount().currency());
        entity.setReference(domain.reference());
        entity.setAppliedAt(domain.appliedAt());
        return entity;
    }

    public static Payment toDomain(PaymentEntity entity) {
        return Payment.rehydrate(
                entity.getId(),
                entity.getLoanId(),
                Money.ofPositive(entity.getAmount(), entity.getCurrency()),
                entity.getReference(),
                entity.getAppliedAt(),
                List.of()
        );
    }
}
