package com.example.mqtt.deviceaccess.security;

import org.springframework.stereotype.Service;

@Service
public class DeviceSecretService {
  private final SecurityProperties properties;

  public DeviceSecretService(SecurityProperties properties) {
    this.properties = properties;
  }

  public String getSecret(String deviceId) {
    return properties.getDeviceSecrets().get(deviceId);
  }
}
