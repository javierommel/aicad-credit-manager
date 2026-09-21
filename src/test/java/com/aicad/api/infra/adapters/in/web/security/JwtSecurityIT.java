package com.aicad.api.infra.adapters.in.web.security;

import com.aicad.api.infra.config.OAuthTestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("oauth-test")
@Import(OAuthTestSecurityConfig.class)
class JwtSecurityIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void protectedEndpointReturns401WithoutToken() throws Exception {
        mockMvc.perform(get("/credit-applications/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointAllowsAuthenticatedRequest() throws Exception {
        mockMvc.perform(get("/credit-applications/{id}", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject("test-user")
                                .claim("scope", "credit:read"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CREDIT_APPLICATION_NOT_FOUND"));
    }

    @Test
    void protectedEndpointReturns401ForNonBearerAuthorization() throws Exception {
        mockMvc.perform(get("/credit-applications/{id}", UUID.randomUUID())
                        .header(HttpHeaders.AUTHORIZATION, "Basic not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthEndpointIsPublicWithoutToken() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
