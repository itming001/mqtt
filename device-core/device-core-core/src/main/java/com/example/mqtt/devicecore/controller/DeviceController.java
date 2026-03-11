package com.example.mqtt.devicecore.controller;

import com.example.mqtt.devicecore.api.dto.DeviceDTO;
import com.example.mqtt.devicecore.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/devices")
public class DeviceController {
  private final DeviceService deviceService;

  public DeviceController(DeviceService deviceService) {
    this.deviceService = deviceService;
  }

  @GetMapping("/{deviceId}")
  public ResponseEntity<DeviceDTO> get(@PathVariable String deviceId) {
    return ResponseEntity.ok(deviceService.findByDeviceId(deviceId));
  }
}
