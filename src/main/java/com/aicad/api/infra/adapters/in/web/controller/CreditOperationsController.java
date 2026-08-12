package com.aicad.api.infra.adapters.in.web.controller;

import com.aicad.api.CreditApplicationsApi;
import com.aicad.api.LoansApi;
import com.aicad.api.PaymentsApi;
import com.aicad.api.application.port.in.credit.ApproveCreditApplicationUseCase;
import com.aicad.api.application.port.in.credit.CreateCreditApplicationUseCase;
import com.aicad.api.application.port.in.credit.DisburseLoanUseCase;
import com.aicad.api.application.port.in.credit.GetCreditApplicationUseCase;
import com.aicad.api.application.port.in.credit.GetLoanInstallmentsUseCase;
import com.aicad.api.application.port.in.credit.GetLoanUseCase;
import com.aicad.api.application.port.in.credit.RegisterPaymentUseCase;
import com.aicad.api.application.port.in.credit.RejectCreditApplicationUseCase;
import com.aicad.api.application.port.in.credit.SubmitCreditApplicationUseCase;
import com.aicad.api.infra.adapters.in.web.mapper.CreditWebMapper;
import com.aicad.api.model.ApproveCreditApplicationRequest;
import com.aicad.api.model.CreateCreditApplicationRequest;
import com.aicad.api.model.CreditApplicationResponse;
import com.aicad.api.model.InstallmentListResponse;
import com.aicad.api.model.LoanResponse;
import com.aicad.api.model.PaymentResponse;
import com.aicad.api.model.RegisterPaymentRequest;
import com.aicad.api.model.RejectCreditApplicationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CreditOperationsController implements CreditApplicationsApi, LoansApi, PaymentsApi {

    private final CreateCreditApplicationUseCase createCreditApplicationUseCase;
    private final GetCreditApplicationUseCase getCreditApplicationUseCase;
    private final SubmitCreditApplicationUseCase submitCreditApplicationUseCase;
    private final ApproveCreditApplicationUseCase approveCreditApplicationUseCase;
    private final RejectCreditApplicationUseCase rejectCreditApplicationUseCase;
    private final GetLoanUseCase getLoanUseCase;
    private final GetLoanInstallmentsUseCase getLoanInstallmentsUseCase;
    private final DisburseLoanUseCase disburseLoanUseCase;
    private final RegisterPaymentUseCase registerPaymentUseCase;
    private final CreditWebMapper creditWebMapper;

    @Override
    public ResponseEntity<CreditApplicationResponse> createCreditApplication(
            CreateCreditApplicationRequest request
    ) {
        var view = createCreditApplicationUseCase.create(creditWebMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(creditWebMapper.toResponse(view));
    }

    @Override
    public ResponseEntity<CreditApplicationResponse> getCreditApplication(UUID applicationId) {
        return ResponseEntity.ok(
                creditWebMapper.toResponse(getCreditApplicationUseCase.getById(applicationId)));
    }

    @Override
    public ResponseEntity<CreditApplicationResponse> submitCreditApplication(UUID applicationId) {
        return ResponseEntity.ok(
                creditWebMapper.toResponse(submitCreditApplicationUseCase.submit(applicationId)));
    }

    @Override
    public ResponseEntity<LoanResponse> approveCreditApplication(
            UUID applicationId,
            ApproveCreditApplicationRequest request
    ) {
        return ResponseEntity.ok(
                creditWebMapper.toResponse(
                        approveCreditApplicationUseCase.approve(
                                creditWebMapper.toCommand(applicationId, request))));
    }

    @Override
    public ResponseEntity<CreditApplicationResponse> rejectCreditApplication(
            UUID applicationId,
            RejectCreditApplicationRequest request
    ) {
        return ResponseEntity.ok(
                creditWebMapper.toResponse(
                        rejectCreditApplicationUseCase.reject(
                                creditWebMapper.toCommand(applicationId, request))));
    }

    @Override
    public ResponseEntity<LoanResponse> getLoan(UUID loanId) {
        return ResponseEntity.ok(creditWebMapper.toResponse(getLoanUseCase.getById(loanId)));
    }

    @Override
    public ResponseEntity<InstallmentListResponse> getLoanInstallments(UUID loanId) {
        return ResponseEntity.ok(
                creditWebMapper.toResponse(getLoanInstallmentsUseCase.getByLoanId(loanId)));
    }

    @Override
    public ResponseEntity<LoanResponse> disburseLoan(UUID loanId) {
        return ResponseEntity.ok(creditWebMapper.toResponse(disburseLoanUseCase.disburse(loanId)));
    }

    @Override
    public ResponseEntity<PaymentResponse> registerPayment(
            UUID loanId,
            RegisterPaymentRequest request
    ) {
        var view = registerPaymentUseCase.register(creditWebMapper.toCommand(loanId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(creditWebMapper.toResponse(view));
    }
}
