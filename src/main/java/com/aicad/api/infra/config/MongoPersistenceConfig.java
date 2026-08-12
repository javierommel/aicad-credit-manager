package com.aicad.api.infra.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@ConditionalOnProperty(name = "credit.persistence.adapter", havingValue = "mongo")
@EnableMongoRepositories(basePackages = "com.aicad.api.infra.adapters.out.persistence.mongo.repo")
public class MongoPersistenceConfig {
}
