package com.aicad.api.infra.adapters.in.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class SystemControllerTest {

    @Test
    void returnsHealthResponse() {
        SystemController controller = new SystemController();
        ReflectionTestUtils.setField(controller, "appVersion", "0.1.0-SNAPSHOT");

        var response = controller.getHealth();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("UP");
        assertThat(response.getBody().getService()).isEqualTo("credit-manager");
        assertThat(response.getBody().getVersion()).isEqualTo("0.1.0-SNAPSHOT");
    }
}
