package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.PaymentDocument;

import java.util.List;

public final class PaymentMongoMapper {

    private PaymentMongoMapper() {
    }

    public static PaymentDocument toDocument(Payment domain) {
        PaymentDocument document = new PaymentDocument();
        document.setId(domain.id());
        document.setLoanId(domain.loanId());
        document.setAmount(domain.amount().amount());
        document.setCurrency(domain.amount().currency());
        document.setReference(domain.reference());
        document.setAppliedAt(domain.appliedAt());
        return document;
    }

    public static Payment toDomain(PaymentDocument document) {
        return Payment.rehydrate(
                document.getId(),
                document.getLoanId(),
                Money.ofPositive(document.getAmount(), document.getCurrency()),
                document.getReference(),
                document.getAppliedAt(),
                List.of()
        );
    }
}
