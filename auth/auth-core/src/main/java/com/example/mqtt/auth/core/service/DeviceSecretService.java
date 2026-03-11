package com.example.mqtt.auth.core.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceSecretService {
  private final Map<String, String> secrets = new ConcurrentHashMap<>();

  public DeviceSecretService() {
    // TODO: 从 MySQL 或配置中心加载
    secrets.put("dev001", "secret-demo-001");
  }

  public String getSecret(String deviceId) {
    return secrets.get(deviceId);
  }
}
