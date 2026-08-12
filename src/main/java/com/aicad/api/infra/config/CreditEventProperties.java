package com.aicad.api.infra.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "credit.events")
@Getter
@Setter
public class CreditEventProperties {

    private String publisher = "rabbit";
    private String topic = "credit.domain.events";
}
