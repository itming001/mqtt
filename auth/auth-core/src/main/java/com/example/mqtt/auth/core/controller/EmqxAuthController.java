package com.example.mqtt.auth.core.controller;

import com.example.mqtt.auth.core.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v5")
public class EmqxAuthController {
  private final AuthService authService;

  public EmqxAuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/authentication")
  public ResponseEntity<Map<String, Object>> authenticate(@RequestBody Map<String, Object> body) {
    String deviceId = value(body, "username");
    String timestamp = value(body, "timestamp");
    String nonce = value(body, "nonce");
    String sign = value(body, "password");

    boolean ok = authService.authenticate(deviceId, timestamp, nonce, sign);
    Map<String, Object> resp = new HashMap<>();
    resp.put("result", ok ? "allow" : "deny");
    return ResponseEntity.ok(resp);
  }

  private String value(Map<String, Object> body, String key) {
    Object v = body.get(key);
    return v == null ? null : String.valueOf(v);
  }
}
