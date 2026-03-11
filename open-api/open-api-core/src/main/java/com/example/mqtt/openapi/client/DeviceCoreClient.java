package com.example.mqtt.openapi.client;

import com.example.mqtt.devicecore.api.dto.DeviceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "device-core-service")
public interface DeviceCoreClient {
  @GetMapping("/devices/{deviceId}")
  DeviceDTO get(@PathVariable("deviceId") String deviceId);
}
