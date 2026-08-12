package com.aicad.api.infra.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "jpa", matchIfMissing = true)
@EnableJpaRepositories(basePackages = "com.aicad.api.infra.adapters.out.persistence.jpa.repo")
public class JpaPersistenceConfig {
}
