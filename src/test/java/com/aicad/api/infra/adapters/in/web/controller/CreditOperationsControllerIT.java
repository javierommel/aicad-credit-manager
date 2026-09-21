package com.aicad.api.infra.adapters.in.web.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CreditOperationsControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void happyPathFromHttpToPersistence() throws Exception {
        UUID customerId = UUID.randomUUID();

        MvcResult createResult = mockMvc.perform(post("/credit-applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "requestedAmount": {"amount": 8000, "currency": "USD"},
                                  "termMonths": 6,
                                  "purpose": "Integration test"
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        String applicationId = readJsonPath(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/credit-applications/{id}/submit", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        MvcResult approveResult = mockMvc.perform(post("/credit-applications/{id}/approve", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "approvedAmount": {"amount": 8000, "currency": "USD"},
                                  "annualInterestRate": 0.12
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_DISBURSEMENT"))
                .andReturn();

        String loanId = readJsonPath(approveResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/loans/{id}/disburse", loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/loans/{id}/installments", loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.installments.length()").value(6));

        mockMvc.perform(get("/credit-applications/{id}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void returnsNotFoundForUnknownApplication() throws Exception {
        UUID unknownId = UUID.randomUUID();

        mockMvc.perform(get("/credit-applications/{id}", unknownId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CREDIT_APPLICATION_NOT_FOUND"));
    }

    @Test
    void returnsConflictWhenApprovingDraftApplication() throws Exception {
        UUID customerId = UUID.randomUUID();

        MvcResult createResult = mockMvc.perform(post("/credit-applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "requestedAmount": {"amount": 5000, "currency": "USD"},
                                  "termMonths": 6,
                                  "purpose": "Conflict test"
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn();

        String applicationId = readJsonPath(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/credit-applications/{id}/approve", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "approvedAmount": {"amount": 5000, "currency": "USD"},
                                  "annualInterestRate": 0.12
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE"));
    }

    @Test
    void returnsBadRequestForInvalidCreateRequest() throws Exception {
        mockMvc.perform(post("/credit-applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "requestedAmount": {"amount": 0, "currency": "USD"},
                                  "termMonths": 6,
                                  "purpose": "Invalid amount"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownLoan() throws Exception {
        mockMvc.perform(get("/loans/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LOAN_NOT_FOUND"));
    }

    private static String readJsonPath(String json, String path) {
        return JsonPath.read(json, path);
    }
}
