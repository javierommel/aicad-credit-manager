package com.aicad.api.infra.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({CreditEventProperties.class, CreditPersistenceProperties.class})
public class CreditInfrastructurePropertiesConfig {
}
