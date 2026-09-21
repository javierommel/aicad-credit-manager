package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.CreditApplicationSnapshot;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.CreditApplicationDocument;

public final class CreditApplicationMongoMapper {

    private CreditApplicationMongoMapper() {
    }

    public static CreditApplicationDocument toDocument(CreditApplication domain) {
        CreditApplicationDocument document = new CreditApplicationDocument();
        document.setId(domain.id());
        document.setCustomerId(domain.customerId().value());
        document.setRequestedAmount(domain.requestedAmount().amount());
        document.setCurrency(domain.requestedAmount().currency());
        document.setTermMonths(domain.term().months());
        document.setPurpose(domain.purpose());
        document.setStatus(domain.status());
        document.setRejectionReason(domain.rejectionReason().orElse(null));
        document.setCreatedAt(domain.createdAt());
        document.setUpdatedAt(domain.updatedAt());
        return document;
    }

    public static CreditApplication toDomain(CreditApplicationDocument document) {
        return CreditApplication.rehydrate(new CreditApplicationSnapshot(
                document.getId(),
                CustomerId.of(document.getCustomerId()),
                Money.ofPositive(document.getRequestedAmount(), document.getCurrency()),
                Term.of(document.getTermMonths()),
                document.getPurpose(),
                document.getStatus(),
                document.getRejectionReason(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        ));
    }
}
