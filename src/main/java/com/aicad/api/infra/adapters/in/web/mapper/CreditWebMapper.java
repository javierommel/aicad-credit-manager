package com.aicad.api.infra.adapters.in.web.mapper;

import com.aicad.api.application.dto.credit.command.ApproveCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.dto.credit.command.RegisterPaymentCommand;
import com.aicad.api.application.dto.credit.command.RejectCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.CreditApplicationView;
import com.aicad.api.application.dto.credit.view.InstallmentListView;
import com.aicad.api.application.dto.credit.view.InstallmentView;
import com.aicad.api.application.dto.credit.view.LoanView;
import com.aicad.api.application.dto.credit.view.MoneyView;
import com.aicad.api.application.dto.credit.view.PaymentView;
import com.aicad.api.model.ApproveCreditApplicationRequest;
import com.aicad.api.model.CreateCreditApplicationRequest;
import com.aicad.api.model.CreditApplicationResponse;
import com.aicad.api.model.CreditApplicationStatus;
import com.aicad.api.model.InstallmentListResponse;
import com.aicad.api.model.InstallmentResponse;
import com.aicad.api.model.InstallmentStatus;
import com.aicad.api.model.LoanResponse;
import com.aicad.api.model.LoanStatus;
import com.aicad.api.model.Money;
import com.aicad.api.model.PaymentResponse;
import com.aicad.api.model.RegisterPaymentRequest;
import com.aicad.api.model.RejectCreditApplicationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CreditWebMapper {

    @Mapping(target = "requestedAmount", source = "requestedAmount.amount", qualifiedByName = "doubleToBigDecimal")
    @Mapping(target = "currency", source = "requestedAmount.currency")
    CreateCreditApplicationCommand toCommand(CreateCreditApplicationRequest request);

    @Mapping(target = "applicationId", source = "applicationId")
    @Mapping(target = "approvedAmount", source = "request.approvedAmount.amount", qualifiedByName = "doubleToBigDecimal")
    @Mapping(target = "currency", source = "request.approvedAmount.currency")
    @Mapping(target = "annualInterestRate", source = "request.annualInterestRate", qualifiedByName = "doubleToBigDecimal")
    ApproveCreditApplicationCommand toCommand(UUID applicationId, ApproveCreditApplicationRequest request);

    @Mapping(target = "applicationId", source = "applicationId")
    RejectCreditApplicationCommand toCommand(UUID applicationId, RejectCreditApplicationRequest request);

    @Mapping(target = "loanId", source = "loanId")
    @Mapping(target = "amount", source = "request.amount.amount", qualifiedByName = "doubleToBigDecimal")
    @Mapping(target = "currency", source = "request.amount.currency")
    @Mapping(target = "reference", source = "request.reference")
    RegisterPaymentCommand toCommand(UUID loanId, RegisterPaymentRequest request);

    @Named("doubleToBigDecimal")
    default BigDecimal doubleToBigDecimal(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    default CreditApplicationResponse toResponse(CreditApplicationView view) {
        CreditApplicationResponse response = new CreditApplicationResponse(
                view.id(),
                view.customerId(),
                toApiMoney(view.requestedAmount()),
                view.termMonths(),
                view.purpose(),
                toApiCreditApplicationStatus(view.status()),
                toOffsetDateTime(view.createdAt())
        );
        response.rejectionReason(view.rejectionReason());
        if (view.updatedAt() != null) {
            response.updatedAt(toOffsetDateTime(view.updatedAt()));
        }
        return response;
    }

    default LoanResponse toResponse(LoanView view) {
        LoanResponse response = new LoanResponse(
                view.id(),
                view.applicationId(),
                view.customerId(),
                toApiMoney(view.principal()),
                view.annualInterestRate().doubleValue(),
                view.termMonths(),
                toApiLoanStatus(view.status()),
                toOffsetDateTime(view.createdAt())
        );
        if (view.disbursedAt() != null) {
            response.disbursedAt(toOffsetDateTime(view.disbursedAt()));
        }
        return response;
    }

    default InstallmentListResponse toResponse(InstallmentListView view) {
        InstallmentListResponse response = new InstallmentListResponse(view.loanId(), null);
        response.installments(view.installments().stream().map(this::toResponse).toList());
        return response;
    }

    default InstallmentResponse toResponse(InstallmentView view) {
        return new InstallmentResponse(
                view.number(),
                view.dueDate(),
                toApiMoney(view.principal()),
                toApiMoney(view.interest()),
                toApiMoney(view.total()),
                toApiInstallmentStatus(view.status())
        );
    }

    default PaymentResponse toResponse(PaymentView view) {
        return new PaymentResponse(
                view.id(),
                view.loanId(),
                toApiMoney(view.amount()),
                view.reference(),
                toOffsetDateTime(view.appliedAt())
        );
    }

    default Money toApiMoney(MoneyView view) {
        return new Money(view.amount().doubleValue(), view.currency());
    }

    default CreditApplicationStatus toApiCreditApplicationStatus(
            com.aicad.api.domain.model.credit.CreditApplicationStatus status
    ) {
        return CreditApplicationStatus.fromValue(status.name());
    }

    default LoanStatus toApiLoanStatus(com.aicad.api.domain.model.credit.LoanStatus status) {
        return LoanStatus.fromValue(status.name());
    }

    default InstallmentStatus toApiInstallmentStatus(
            com.aicad.api.domain.model.credit.InstallmentStatus status
    ) {
        return InstallmentStatus.fromValue(status.name());
    }

    default OffsetDateTime toOffsetDateTime(Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
