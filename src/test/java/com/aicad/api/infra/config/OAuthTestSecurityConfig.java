package com.aicad.api.infra.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * Decoder JWT en memoria para {@code oauth-test}: ejercita la cadena OAuth2 Resource Server sin IdP externo.
 */
@TestConfiguration
@Profile("oauth-test")
public class OAuthTestSecurityConfig {

    @Bean
    JwtDecoder jwtDecoder() {
        return token -> Jwt.withTokenValue(token)
                .header("alg", "none")
                .subject("test-user")
                .claim("scope", "credit:read credit:write")
                .build();
    }
}
