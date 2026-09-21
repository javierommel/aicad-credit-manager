package com.aicad.api.infra.adapters.out.persistence.jpa.mapper;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.CreditApplicationSnapshot;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.CreditApplicationEntity;

public final class CreditApplicationJpaMapper {

    private CreditApplicationJpaMapper() {
    }

    public static CreditApplicationEntity toEntity(CreditApplication domain) {
        CreditApplicationEntity entity = new CreditApplicationEntity();
        entity.setId(domain.id());
        entity.setCustomerId(domain.customerId().value());
        entity.setRequestedAmount(domain.requestedAmount().amount());
        entity.setCurrency(domain.requestedAmount().currency());
        entity.setTermMonths(domain.term().months());
        entity.setPurpose(domain.purpose());
        entity.setStatus(domain.status());
        entity.setRejectionReason(domain.rejectionReason().orElse(null));
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }

    public static CreditApplication toDomain(CreditApplicationEntity entity) {
        return CreditApplication.rehydrate(new CreditApplicationSnapshot(
                entity.getId(),
                CustomerId.of(entity.getCustomerId()),
                Money.ofPositive(entity.getRequestedAmount(), entity.getCurrency()),
                Term.of(entity.getTermMonths()),
                entity.getPurpose(),
                entity.getStatus(),
                entity.getRejectionReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        ));
    }
}
