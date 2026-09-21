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
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import com.aicad.api.domain.model.credit.InstallmentStatus;
import com.aicad.api.domain.model.credit.LoanStatus;
import com.aicad.api.model.ApproveCreditApplicationRequest;
import com.aicad.api.model.CreateCreditApplicationRequest;
import com.aicad.api.model.CreditApplicationResponse;
import com.aicad.api.model.InstallmentListResponse;
import com.aicad.api.model.LoanResponse;
import com.aicad.api.model.Money;
import com.aicad.api.model.PaymentResponse;
import com.aicad.api.model.RegisterPaymentRequest;
import com.aicad.api.model.RejectCreditApplicationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CreditWebMapperTest {

    private static final Instant CREATED_AT = Instant.parse("2026-07-06T15:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-07-06T16:00:00Z");
    private static final Instant DISBURSED_AT = Instant.parse("2026-07-07T10:00:00Z");

    private CreditWebMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CreditWebMapperImpl();
    }

    @Test
    void createCommandReturnsNullForNullRequest() {
        assertThat(mapper.toCommand((CreateCreditApplicationRequest) null)).isNull();
    }

    @Test
    void mapsCreateCreditApplicationRequestToCommand() {
        UUID customerId = UUID.randomUUID();
        CreateCreditApplicationRequest request = new CreateCreditApplicationRequest(
                customerId,
                new Money(5000.0, "USD"),
                12,
                "Education"
        );

        CreateCreditApplicationCommand command = mapper.toCommand(request);

        assertThat(command.customerId()).isEqualTo(customerId);
        assertThat(command.requestedAmount()).isEqualByComparingTo("5000.0");
        assertThat(command.currency()).isEqualTo("USD");
        assertThat(command.termMonths()).isEqualTo(12);
        assertThat(command.purpose()).isEqualTo("Education");
    }

    @Test
    void mapsCreateCommandWhenNestedMoneyFieldsAreNull() {
        CreateCreditApplicationRequest request = new CreateCreditApplicationRequest(
                UUID.randomUUID(),
                null,
                null,
                "No amount"
        );

        CreateCreditApplicationCommand command = mapper.toCommand(request);

        assertThat(command.requestedAmount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.termMonths()).isZero();
    }

    @Test
    void mapsCreateCommandWhenMoneyAmountIsNull() {
        CreateCreditApplicationRequest request = new CreateCreditApplicationRequest(
                UUID.randomUUID(),
                new Money(null, "USD"),
                12,
                "Missing amount"
        );

        CreateCreditApplicationCommand command = mapper.toCommand(request);

        assertThat(command.requestedAmount()).isNull();
        assertThat(command.currency()).isEqualTo("USD");
    }

    @Test
    void mapsCreateCommandWhenMoneyCurrencyIsNull() {
        CreateCreditApplicationRequest request = new CreateCreditApplicationRequest(
                UUID.randomUUID(),
                new Money(2500.0, null),
                12,
                "Missing currency"
        );

        CreateCreditApplicationCommand command = mapper.toCommand(request);

        assertThat(command.requestedAmount()).isEqualByComparingTo("2500.0");
        assertThat(command.currency()).isNull();
    }

    @Test
    void approveCommandReturnsNullWhenBothArgumentsAreNull() {
        assertThat(mapper.toCommand(null, (ApproveCreditApplicationRequest) null)).isNull();
    }

    @Test
    void mapsApproveCreditApplicationRequestToCommand() {
        UUID applicationId = UUID.randomUUID();
        ApproveCreditApplicationRequest request = new ApproveCreditApplicationRequest(
                new Money(8000.0, "USD"),
                0.12
        );

        ApproveCreditApplicationCommand command = mapper.toCommand(applicationId, request);

        assertThat(command.applicationId()).isEqualTo(applicationId);
        assertThat(command.approvedAmount()).isEqualByComparingTo("8000.0");
        assertThat(command.currency()).isEqualTo("USD");
        assertThat(command.annualInterestRate()).isEqualByComparingTo("0.12");
    }

    @Test
    void mapsApproveCommandWhenApplicationIdIsNull() {
        ApproveCreditApplicationRequest request = new ApproveCreditApplicationRequest(
                new Money(1000.0, "USD"),
                0.1
        );

        ApproveCreditApplicationCommand command = mapper.toCommand(null, request);

        assertThat(command.applicationId()).isNull();
        assertThat(command.approvedAmount()).isEqualByComparingTo("1000.0");
    }

    @Test
    void mapsApproveCommandWithOnlyApplicationId() {
        UUID applicationId = UUID.randomUUID();

        ApproveCreditApplicationCommand command = mapper.toCommand(applicationId, (ApproveCreditApplicationRequest) null);

        assertThat(command.applicationId()).isEqualTo(applicationId);
        assertThat(command.approvedAmount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.annualInterestRate()).isNull();
    }

    @Test
    void mapsApproveCommandWhenApprovedAmountIsNull() {
        UUID applicationId = UUID.randomUUID();
        ApproveCreditApplicationRequest request = new ApproveCreditApplicationRequest(null, 0.15);

        ApproveCreditApplicationCommand command = mapper.toCommand(applicationId, request);

        assertThat(command.applicationId()).isEqualTo(applicationId);
        assertThat(command.approvedAmount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.annualInterestRate()).isEqualByComparingTo("0.15");
    }

    @Test
    void mapsApproveCommandWhenApprovedAmountHasNullFields() {
        UUID applicationId = UUID.randomUUID();
        ApproveCreditApplicationRequest request = new ApproveCreditApplicationRequest(new Money(null, null), null);

        ApproveCreditApplicationCommand command = mapper.toCommand(applicationId, request);

        assertThat(command.approvedAmount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.annualInterestRate()).isNull();
    }

    @Test
    void rejectCommandReturnsNullWhenBothArgumentsAreNull() {
        assertThat(mapper.toCommand(null, (RejectCreditApplicationRequest) null)).isNull();
    }

    @Test
    void mapsRejectCreditApplicationRequestToCommand() {
        UUID applicationId = UUID.randomUUID();
        RejectCreditApplicationRequest request = new RejectCreditApplicationRequest("Insufficient income");

        RejectCreditApplicationCommand command = mapper.toCommand(applicationId, request);

        assertThat(command.applicationId()).isEqualTo(applicationId);
        assertThat(command.reason()).isEqualTo("Insufficient income");
    }

    @Test
    void mapsRejectCommandWhenApplicationIdIsNull() {
        RejectCreditApplicationRequest request = new RejectCreditApplicationRequest("Risk policy");

        RejectCreditApplicationCommand command = mapper.toCommand(null, request);

        assertThat(command.applicationId()).isNull();
        assertThat(command.reason()).isEqualTo("Risk policy");
    }

    @Test
    void mapsRejectCommandWithOnlyApplicationId() {
        UUID applicationId = UUID.randomUUID();

        RejectCreditApplicationCommand command = mapper.toCommand(applicationId, (RejectCreditApplicationRequest) null);

        assertThat(command.applicationId()).isEqualTo(applicationId);
        assertThat(command.reason()).isNull();
    }

    @Test
    void registerPaymentCommandReturnsNullWhenBothArgumentsAreNull() {
        assertThat(mapper.toCommand(null, (RegisterPaymentRequest) null)).isNull();
    }

    @Test
    void mapsRegisterPaymentRequestToCommand() {
        UUID loanId = UUID.randomUUID();
        RegisterPaymentRequest request = new RegisterPaymentRequest(
                new Money(150.0, "USD"),
                "PAY-001"
        );

        RegisterPaymentCommand command = mapper.toCommand(loanId, request);

        assertThat(command.loanId()).isEqualTo(loanId);
        assertThat(command.amount()).isEqualByComparingTo("150.0");
        assertThat(command.currency()).isEqualTo("USD");
        assertThat(command.reference()).isEqualTo("PAY-001");
    }

    @Test
    void mapsRegisterPaymentCommandWhenLoanIdIsNull() {
        RegisterPaymentRequest request = new RegisterPaymentRequest(new Money(75.0, "USD"), "PAY-005");

        RegisterPaymentCommand command = mapper.toCommand(null, request);

        assertThat(command.loanId()).isNull();
        assertThat(command.amount()).isEqualByComparingTo("75.0");
    }

    @Test
    void mapsRegisterPaymentCommandWithOnlyLoanId() {
        UUID loanId = UUID.randomUUID();

        RegisterPaymentCommand command = mapper.toCommand(loanId, (RegisterPaymentRequest) null);

        assertThat(command.loanId()).isEqualTo(loanId);
        assertThat(command.amount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.reference()).isNull();
    }

    @Test
    void mapsRegisterPaymentCommandWhenAmountIsNull() {
        UUID loanId = UUID.randomUUID();
        RegisterPaymentRequest request = new RegisterPaymentRequest(null, "PAY-003");

        RegisterPaymentCommand command = mapper.toCommand(loanId, request);

        assertThat(command.loanId()).isEqualTo(loanId);
        assertThat(command.amount()).isNull();
        assertThat(command.currency()).isNull();
        assertThat(command.reference()).isEqualTo("PAY-003");
    }

    @Test
    void mapsRegisterPaymentCommandWhenAmountHasNullFields() {
        UUID loanId = UUID.randomUUID();
        RegisterPaymentRequest request = new RegisterPaymentRequest(new Money(null, "USD"), "PAY-004");

        RegisterPaymentCommand command = mapper.toCommand(loanId, request);

        assertThat(command.amount()).isNull();
        assertThat(command.currency()).isEqualTo("USD");
    }

    @Test
    void mapsRegisterPaymentCommandWhenAmountCurrencyIsNull() {
        UUID loanId = UUID.randomUUID();
        RegisterPaymentRequest request = new RegisterPaymentRequest(new Money(90.0, null), "PAY-006");

        RegisterPaymentCommand command = mapper.toCommand(loanId, request);

        assertThat(command.amount()).isEqualByComparingTo("90.0");
        assertThat(command.currency()).isNull();
    }

    @Test
    void mapsApproveCommandWhenApprovedAmountCurrencyIsNull() {
        UUID applicationId = UUID.randomUUID();
        ApproveCreditApplicationRequest request = new ApproveCreditApplicationRequest(new Money(500.0, null), 0.11);

        ApproveCreditApplicationCommand command = mapper.toCommand(applicationId, request);

        assertThat(command.approvedAmount()).isEqualByComparingTo("500.0");
        assertThat(command.currency()).isNull();
    }

    @Test
    void doubleToBigDecimalHandlesNull() {
        assertThat(mapper.doubleToBigDecimal(null)).isNull();
        assertThat(mapper.doubleToBigDecimal(12.5)).isEqualByComparingTo("12.5");
    }

    @Test
    void mapsCreditApplicationViewWithUpdatedAt() {
        UUID id = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        CreditApplicationView view = new CreditApplicationView(
                id,
                customerId,
                new MoneyView(new BigDecimal("3000.00"), "USD"),
                6,
                "Travel",
                CreditApplicationStatus.APPROVED,
                null,
                CREATED_AT,
                UPDATED_AT
        );

        CreditApplicationResponse response = mapper.toResponse(view);

        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getCustomerId()).isEqualTo(customerId);
        assertThat(response.getStatus().name()).isEqualTo("APPROVED");
        assertThat(response.getUpdatedAt()).isNotNull();
    }

    @Test
    void mapsCreditApplicationViewWithoutUpdatedAt() {
        CreditApplicationView view = new CreditApplicationView(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyView(new BigDecimal("3000.00"), "USD"),
                6,
                "Travel",
                CreditApplicationStatus.DRAFT,
                "Rejected for test",
                CREATED_AT,
                null
        );

        CreditApplicationResponse response = mapper.toResponse(view);

        assertThat(response.getRejectionReason()).isEqualTo("Rejected for test");
        assertThat(response.getUpdatedAt()).isNull();
    }

    @Test
    void mapsLoanViewWithDisbursedAt() {
        UUID loanId = UUID.randomUUID();
        LoanView view = new LoanView(
                loanId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyView(new BigDecimal("8000.00"), "USD"),
                new BigDecimal("0.12"),
                12,
                LoanStatus.ACTIVE,
                DISBURSED_AT,
                CREATED_AT
        );

        LoanResponse response = mapper.toResponse(view);

        assertThat(response.getId()).isEqualTo(loanId);
        assertThat(response.getStatus().name()).isEqualTo("ACTIVE");
        assertThat(response.getDisbursedAt()).isNotNull();
    }

    @Test
    void mapsLoanViewWithoutDisbursedAt() {
        LoanView view = new LoanView(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyView(new BigDecimal("8000.00"), "USD"),
                new BigDecimal("0.12"),
                12,
                LoanStatus.PENDING_DISBURSEMENT,
                null,
                CREATED_AT
        );

        LoanResponse response = mapper.toResponse(view);

        assertThat(response.getStatus().name()).isEqualTo("PENDING_DISBURSEMENT");
        assertThat(response.getDisbursedAt()).isNull();
    }

    @Test
    void mapsInstallmentListAndPaymentViews() {
        UUID loanId = UUID.randomUUID();
        InstallmentListView installmentListView = new InstallmentListView(
                loanId,
                List.of(new InstallmentView(
                        1,
                        LocalDate.of(2026, 8, 1),
                        new MoneyView(new BigDecimal("100.00"), "USD"),
                        new MoneyView(new BigDecimal("10.00"), "USD"),
                        new MoneyView(new BigDecimal("110.00"), "USD"),
                        InstallmentStatus.PENDING
                ))
        );

        InstallmentListResponse installmentListResponse = mapper.toResponse(installmentListView);

        assertThat(installmentListResponse.getLoanId()).isEqualTo(loanId);
        assertThat(installmentListResponse.getInstallments()).hasSize(1);
        assertThat(installmentListResponse.getInstallments().getFirst().getStatus().name()).isEqualTo("PENDING");

        PaymentView paymentView = new PaymentView(
                UUID.randomUUID(),
                loanId,
                new MoneyView(new BigDecimal("110.00"), "USD"),
                "PAY-002",
                CREATED_AT
        );

        PaymentResponse paymentResponse = mapper.toResponse(paymentView);

        assertThat(paymentResponse.getLoanId()).isEqualTo(loanId);
        assertThat(paymentResponse.getAmount().getAmount()).isEqualTo(110.0);
        assertThat(paymentResponse.getReference()).isEqualTo("PAY-002");
    }
}
