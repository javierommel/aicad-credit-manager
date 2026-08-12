package com.aicad.api.infra.adapters.in.web.handler;

import com.aicad.api.model.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class CreditExceptionHandlerTest {

    private final CreditExceptionHandler handler = new CreditExceptionHandler();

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
