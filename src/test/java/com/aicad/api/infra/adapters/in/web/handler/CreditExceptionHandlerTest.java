package com.aicad.api.infra.adapters.in.web.handler;

import com.aicad.api.application.exception.CustomerNotFoundException;
import com.aicad.api.domain.exception.CreditApplicationNotFoundException;
import com.aicad.api.domain.exception.InvalidCreditApplicationStateException;
import com.aicad.api.domain.exception.DomainException;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.exception.InvalidLoanStateException;
import com.aicad.api.domain.exception.LoanNotFoundException;
import com.aicad.api.model.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CreditExceptionHandlerTest {

    private final CreditExceptionHandler handler = new CreditExceptionHandler();

    @Test
    void creditApplicationNotFoundReturns404() {
        ResponseEntity<ErrorResponse> response = handler.handleCreditApplicationNotFound(
                new CreditApplicationNotFoundException(UUID.randomUUID()));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("CREDIT_APPLICATION_NOT_FOUND");
    }

    @Test
    void loanNotFoundReturns404() {
        ResponseEntity<ErrorResponse> response = handler.handleLoanNotFound(new LoanNotFoundException(UUID.randomUUID()));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getCode()).isEqualTo("LOAN_NOT_FOUND");
    }

    @Test
    void customerNotFoundReturns404() {
        ResponseEntity<ErrorResponse> response = handler.handleCustomerNotFound(
                new CustomerNotFoundException("Customer not found: " + UUID.randomUUID()));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getCode()).isEqualTo("CUSTOMER_NOT_FOUND");
    }

    @Test
    void invalidStateReturns409() {
        ResponseEntity<ErrorResponse> response = handler.handleStateConflict(
                new InvalidCreditApplicationStateException(
                        com.aicad.api.domain.model.credit.CreditApplicationStatus.DRAFT,
                        "approve"
                ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getCode()).isEqualTo("INVALID_STATE");
    }

    @Test
    void invalidLoanStateReturns409() {
        ResponseEntity<ErrorResponse> response = handler.handleStateConflict(
                new InvalidLoanStateException(com.aicad.api.domain.model.credit.LoanStatus.ACTIVE, "disburse"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getCode()).isEqualTo("INVALID_STATE");
    }

    @Test
    void invalidDomainValueReturns400() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidDomainValue(
                new InvalidDomainValueException("invalid amount"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getCode()).isEqualTo("INVALID_REQUEST");
    }

    @Test
    void genericDomainExceptionReturns400() {
        ResponseEntity<ErrorResponse> response = handler.handleDomainException(
                new DomainException("business rule violated") {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getCode()).isEqualTo("DOMAIN_ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("business rule violated");
    }

    @Test
    void validationErrorReturnsFieldMessage() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "command");
        bindingResult.addError(new FieldError("command", "amount", "must be positive"));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidation(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getCode()).isEqualTo("VALIDATION_FAILED");
        assertThat(response.getBody().getMessage()).contains("amount");
    }

    @Test
    void validationErrorWithoutFieldErrorsUsesFallbackMessage() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "command");
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidation(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getCode()).isEqualTo("VALIDATION_FAILED");
        assertThat(response.getBody().getMessage()).isEqualTo("Validation failed");
    }

    @Test
    void unexpectedExceptionDoesNotExposeInternalDetails() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(
                new RuntimeException("database password leaked"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INTERNAL_ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("An unexpected error occurred");
        assertThat(response.getBody().getMessage()).doesNotContain("password");
    }
}
