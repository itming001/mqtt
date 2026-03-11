package com.example.mqtt.acl.core.controller;

import com.example.mqtt.acl.core.service.AclService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v5")
public class EmqxAclController {
  private final AclService aclService;

  public EmqxAclController(AclService aclService) {
    this.aclService = aclService;
  }

  @PostMapping("/authorization")
  public ResponseEntity<Map<String, Object>> authorize(@RequestBody Map<String, Object> body) {
    String deviceId = value(body, "username");
    String topic = value(body, "topic");
    String action = value(body, "action");

    boolean ok = aclService.allow(deviceId, topic, action);
    Map<String, Object> resp = new HashMap<>();
    resp.put("result", ok ? "allow" : "deny");
    return ResponseEntity.ok(resp);
  }

  private String value(Map<String, Object> body, String key) {
    Object v = body.get(key);
    return v == null ? null : String.valueOf(v);
  }
}
