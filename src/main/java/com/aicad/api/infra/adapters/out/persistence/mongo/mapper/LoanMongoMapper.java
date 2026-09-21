package com.aicad.api.infra.adapters.out.persistence.mongo.mapper;

import com.aicad.api.domain.model.credit.AmortizationSchedule;
import com.aicad.api.domain.model.credit.Installment;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.LoanSnapshot;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.infra.adapters.out.persistence.common.PersistenceMappingSupport;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.InstallmentDocument;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.LoanDocument;

import java.util.ArrayList;
import java.util.List;

public final class LoanMongoMapper {

    private LoanMongoMapper() {
    }

    public static LoanDocument toDocument(Loan domain) {
        LoanDocument document = new LoanDocument();
        applyScalars(document, domain);
        document.setInstallments(toInstallmentDocuments(domain));
        return document;
    }

    public static void updateDocument(LoanDocument document, Loan domain) {
        applyScalars(document, domain);
        document.setInstallments(toInstallmentDocuments(domain));
    }

    public static Loan toDomain(LoanDocument document) {
        List<Installment> installments = document.getInstallments().stream()
                .map(installment -> toInstallmentDomain(installment, document.getCurrency()))
                .toList();

        return Loan.rehydrate(new LoanSnapshot(
                document.getId(),
                document.getApplicationId(),
                CustomerId.of(document.getCustomerId()),
                Money.ofPositive(document.getPrincipalAmount(), document.getCurrency()),
                InterestRate.of(document.getAnnualInterestRate()),
                document.getTermMonths(),
                document.getStatus(),
                AmortizationSchedule.of(installments),
                document.getDisbursedAt(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        ));
    }

    private static void applyScalars(LoanDocument document, Loan domain) {
        document.setId(domain.id());
        document.setApplicationId(domain.applicationId());
        document.setCustomerId(domain.customerId().value());
        document.setPrincipalAmount(domain.principal().amount());
        document.setCurrency(domain.principal().currency());
        document.setAnnualInterestRate(domain.annualInterestRate().annualRate());
        document.setTermMonths(domain.termMonths());
        document.setStatus(domain.status());
        document.setDisbursedAt(domain.disbursedAt().orElse(null));
        document.setCreatedAt(domain.createdAt());
        document.setUpdatedAt(domain.updatedAt());
    }

    private static List<InstallmentDocument> toInstallmentDocuments(Loan domain) {
        List<InstallmentDocument> documents = new ArrayList<>();
        for (Installment installment : domain.schedule().installments()) {
            InstallmentDocument document = new InstallmentDocument();
            document.setId(PersistenceMappingSupport.deterministicInstallmentId(domain.id(), installment.number()));
            document.setNumber(installment.number());
            document.setDueDate(installment.dueDate());
            document.setPrincipalAmount(installment.principal().amount());
            document.setInterestAmount(installment.interest().amount());
            document.setTotalAmount(installment.total().amount());
            document.setPaidAmount(installment.paidAmount().amount());
            document.setStatus(installment.status());
            documents.add(document);
        }
        return documents;
    }

    private static Installment toInstallmentDomain(InstallmentDocument document, String currency) {
        return Installment.rehydrate(
                document.getNumber(),
                document.getDueDate(),
                PersistenceMappingSupport.toMoney(document.getPrincipalAmount(), currency),
                PersistenceMappingSupport.toMoney(document.getInterestAmount(), currency),
                PersistenceMappingSupport.toMoney(document.getTotalAmount(), currency),
                document.getStatus(),
                Money.ofNonNegative(document.getPaidAmount(), currency)
        );
    }
}
