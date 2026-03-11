package com.example.mqtt.deviceaccess.security;

import org.springframework.stereotype.Service;

@Service
public class SignatureValidator {
  public String buildPayload(String deviceId, String timestamp, String nonce, String body) {
    return deviceId + "\n" + timestamp + "\n" + nonce + "\n" + body;
  }

  public boolean verify(String secret, String payload, String sign) {
    String expected = HmacSigner.hmacSha256Hex(secret, payload);
    return expected.equalsIgnoreCase(sign);
  }
}
