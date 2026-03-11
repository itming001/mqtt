package com.example.mqtt.telemetry.controller;

import com.example.mqtt.telemetry.api.dto.DeviceTelemetryDTO;
import com.example.mqtt.telemetry.service.TelemetryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telemetry")
public class TelemetryController {
  private final TelemetryService telemetryService;

  public TelemetryController(TelemetryService telemetryService) {
    this.telemetryService = telemetryService;
  }

  @PostMapping("/ingest")
  public ResponseEntity<String> ingest(@Valid @RequestBody DeviceTelemetryDTO dto) {
    telemetryService.handle(dto);
    return ResponseEntity.ok("ok");
  }
}
