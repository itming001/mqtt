package com.example.mqtt.auth.core.service;

import com.example.mqtt.auth.core.security.SignatureValidator;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {
  private final DeviceSecretService deviceSecretService;
  private final SignatureValidator signatureValidator;
  private final StringRedisTemplate redisTemplate;

  private final long maxSkewSeconds = 300;

  public AuthService(DeviceSecretService deviceSecretService,
                     SignatureValidator signatureValidator,
                     StringRedisTemplate redisTemplate) {
    this.deviceSecretService = deviceSecretService;
    this.signatureValidator = signatureValidator;
    this.redisTemplate = redisTemplate;
  }

  public boolean authenticate(String deviceId, String timestamp, String nonce, String sign) {
    if (isBlank(deviceId) || isBlank(timestamp) || isBlank(nonce) || isBlank(sign)) {
      return false;
    }
    String secret = deviceSecretService.getSecret(deviceId);
    if (secret == null) {
      return false;
    }

    long ts;
    try {
      ts = Long.parseLong(timestamp);
    } catch (NumberFormatException e) {
      return false;
    }
    long now = Instant.now().getEpochSecond();
    long skew = Math.abs(now - ts);
    if (skew > maxSkewSeconds) {
      return false;
    }

    String nonceKey = "mqtt:nonce:" + deviceId + ":" + nonce;
    Boolean firstSeen = redisTemplate.opsForValue().setIfAbsent(nonceKey, "1", maxSkewSeconds, TimeUnit.SECONDS);
    if (Boolean.FALSE.equals(firstSeen)) {
      return false;
    }

    String payload = signatureValidator.buildPayload(deviceId, timestamp, nonce);
    return signatureValidator.verify(secret, payload, sign);
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
