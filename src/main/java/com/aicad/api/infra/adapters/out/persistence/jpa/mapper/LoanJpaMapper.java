package com.aicad.api.infra.adapters.out.persistence.jpa.mapper;

import com.aicad.api.domain.model.credit.AmortizationSchedule;
import com.aicad.api.domain.model.credit.Installment;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.LoanSnapshot;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.infra.adapters.out.persistence.common.PersistenceMappingSupport;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.InstallmentEntity;
import com.aicad.api.infra.adapters.out.persistence.jpa.entity.LoanEntity;

import java.util.ArrayList;
import java.util.List;

public final class LoanJpaMapper {

    private LoanJpaMapper() {
    }

    public static LoanEntity toEntity(Loan domain) {
        LoanEntity entity = new LoanEntity();
        applyScalars(entity, domain);
        entity.setInstallments(toInstallmentEntities(domain, entity));
        return entity;
    }

    public static void updateEntity(LoanEntity entity, Loan domain) {
        applyScalars(entity, domain);
        entity.getInstallments().clear();
        entity.getInstallments().addAll(toInstallmentEntities(domain, entity));
    }

    public static Loan toDomain(LoanEntity entity) {
        List<Installment> installments = entity.getInstallments().stream()
                .map(LoanJpaMapper::toInstallmentDomain)
                .toList();

        return Loan.rehydrate(new LoanSnapshot(
                entity.getId(),
                entity.getApplicationId(),
                CustomerId.of(entity.getCustomerId()),
                Money.ofPositive(entity.getPrincipalAmount(), entity.getCurrency()),
                InterestRate.of(entity.getAnnualInterestRate()),
                entity.getTermMonths(),
                entity.getStatus(),
                AmortizationSchedule.of(installments),
                entity.getDisbursedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        ));
    }

    private static void applyScalars(LoanEntity entity, Loan domain) {
        entity.setId(domain.id());
        entity.setApplicationId(domain.applicationId());
        entity.setCustomerId(domain.customerId().value());
        entity.setPrincipalAmount(domain.principal().amount());
        entity.setCurrency(domain.principal().currency());
        entity.setAnnualInterestRate(domain.annualInterestRate().annualRate());
        entity.setTermMonths(domain.termMonths());
        entity.setStatus(domain.status());
        entity.setDisbursedAt(domain.disbursedAt().orElse(null));
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
    }

    private static List<InstallmentEntity> toInstallmentEntities(Loan domain, LoanEntity loanEntity) {
        List<InstallmentEntity> entities = new ArrayList<>();
        for (Installment installment : domain.schedule().installments()) {
            InstallmentEntity entity = new InstallmentEntity();
            entity.setId(PersistenceMappingSupport.deterministicInstallmentId(domain.id(), installment.number()));
            entity.setLoan(loanEntity);
            entity.setNumber(installment.number());
            entity.setDueDate(installment.dueDate());
            entity.setPrincipalAmount(installment.principal().amount());
            entity.setInterestAmount(installment.interest().amount());
            entity.setTotalAmount(installment.total().amount());
            entity.setPaidAmount(installment.paidAmount().amount());
            entity.setStatus(installment.status());
            entities.add(entity);
        }
        return entities;
    }

    private static Installment toInstallmentDomain(InstallmentEntity entity) {
        String currency = entity.getLoan().getCurrency();
        return Installment.rehydrate(
                entity.getNumber(),
                entity.getDueDate(),
                PersistenceMappingSupport.toMoney(entity.getPrincipalAmount(), currency),
                PersistenceMappingSupport.toMoney(entity.getInterestAmount(), currency),
                PersistenceMappingSupport.toMoney(entity.getTotalAmount(), currency),
                entity.getStatus(),
                Money.ofNonNegative(entity.getPaidAmount(), currency)
        );
    }
}
