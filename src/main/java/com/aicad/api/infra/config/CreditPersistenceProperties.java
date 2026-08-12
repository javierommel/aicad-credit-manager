package com.aicad.api.infra.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "credit.persistence")
@Getter
@Setter
public class CreditPersistenceProperties {

    /** Active persistence adapter: {@code jpa} (PostgreSQL) or {@code mongo} (MongoDB). */
    private String adapter = "jpa";
}
