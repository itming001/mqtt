package com.example.mqtt.auth.core.security;

import org.springframework.stereotype.Service;

@Service
public class SignatureValidator {
  public String buildPayload(String deviceId, String timestamp, String nonce) {
    return deviceId + "\n" + timestamp + "\n" + nonce;
  }

  public boolean verify(String secret, String payload, String sign) {
    String expected = HmacSigner.hmacSha256Hex(secret, payload);
    return expected.equalsIgnoreCase(sign);
  }
}
