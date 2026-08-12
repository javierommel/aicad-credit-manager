package com.aicad.api.application.support;

import com.aicad.api.application.dto.credit.view.CreditApplicationView;
import com.aicad.api.application.dto.credit.view.InstallmentListView;
import com.aicad.api.application.dto.credit.view.InstallmentView;
import com.aicad.api.application.dto.credit.view.LoanView;
import com.aicad.api.application.dto.credit.view.MoneyView;
import com.aicad.api.application.dto.credit.view.PaymentView;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Installment;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;

import java.util.List;

public final class CreditViewMapper {

    private CreditViewMapper() {
    }

    public static CreditApplicationView toView(CreditApplication application) {
        return new CreditApplicationView(
                application.id(),
                application.customerId().value(),
                toMoneyView(application.requestedAmount()),
                application.term().months(),
                application.purpose(),
                application.status(),
                application.rejectionReason().orElse(null),
                application.createdAt(),
                application.updatedAt()
        );
    }

    public static LoanView toView(Loan loan) {
        return new LoanView(
                loan.id(),
                loan.applicationId(),
                loan.customerId().value(),
                toMoneyView(loan.principal()),
                loan.annualInterestRate().annualRate(),
                loan.termMonths(),
                loan.status(),
                loan.disbursedAt().orElse(null),
                loan.createdAt()
        );
    }

    public static InstallmentListView toInstallmentListView(Loan loan) {
        List<InstallmentView> installments = loan.schedule().installments().stream()
                .map(CreditViewMapper::toView)
                .toList();
        return new InstallmentListView(loan.id(), installments);
    }

    public static InstallmentView toView(Installment installment) {
        return new InstallmentView(
                installment.number(),
                installment.dueDate(),
                toMoneyView(installment.principal()),
                toMoneyView(installment.interest()),
                toMoneyView(installment.total()),
                installment.status()
        );
    }

    public static PaymentView toView(Payment payment) {
        return new PaymentView(
                payment.id(),
                payment.loanId(),
                toMoneyView(payment.amount()),
                payment.reference(),
                payment.appliedAt()
        );
    }

    public static MoneyView toMoneyView(Money money) {
        return new MoneyView(money.amount(), money.currency());
    }
}
