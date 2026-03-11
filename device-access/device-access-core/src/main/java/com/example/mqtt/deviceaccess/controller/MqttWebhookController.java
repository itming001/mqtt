package com.example.mqtt.deviceaccess.controller;

import com.example.mqtt.telemetry.api.dto.DeviceTelemetryDTO;
import com.example.mqtt.deviceaccess.service.IngestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
public class MqttWebhookController {
  private final IngestService ingestService;

  public MqttWebhookController(IngestService ingestService) {
    this.ingestService = ingestService;
  }

  @PostMapping("/mqtt")
  public ResponseEntity<String> ingest(@Valid @RequestBody DeviceTelemetryDTO payload) {
    ingestService.handle(payload);
    return ResponseEntity.ok("ok");
  }
}
