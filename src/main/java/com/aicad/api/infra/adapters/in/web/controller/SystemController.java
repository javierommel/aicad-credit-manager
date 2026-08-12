package com.aicad.api.infra.adapters.in.web.controller;

import com.aicad.api.SystemApi;
import com.aicad.api.model.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SystemController implements SystemApi {

    @Value("${app.version:0.0.0}")
    private String appVersion;

    @Override
    public ResponseEntity<HealthResponse> getHealth() {
        HealthResponse response = new HealthResponse();
        response.setStatus("UP");
        response.setService("credit-manager");
        response.setVersion(appVersion);
        return ResponseEntity.ok(response);
    }
}
