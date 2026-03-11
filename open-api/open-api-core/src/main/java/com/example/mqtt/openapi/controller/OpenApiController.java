package com.example.mqtt.openapi.controller;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import com.example.mqtt.devicecore.api.dto.DeviceDTO;
import com.example.mqtt.openapi.client.CommandClient;
import com.example.mqtt.openapi.client.DeviceCoreClient;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/open-api")
public class OpenApiController {
  private final DeviceCoreClient deviceCoreClient;
  private final CommandClient commandClient;

  public OpenApiController(DeviceCoreClient deviceCoreClient, CommandClient commandClient) {
    this.deviceCoreClient = deviceCoreClient;
    this.commandClient = commandClient;
  }

  @GetMapping("/devices/{deviceId}")
  public ResponseEntity<DeviceDTO> getDevice(@PathVariable String deviceId) {
    return ResponseEntity.ok(deviceCoreClient.get(deviceId));
  }

  @PostMapping("/commands")
  public ResponseEntity<String> createCommand(@Valid @RequestBody CommandRequestDTO request) {
    return ResponseEntity.ok(commandClient.create(request));
  }
}
