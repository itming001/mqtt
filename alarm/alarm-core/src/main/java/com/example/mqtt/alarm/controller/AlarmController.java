package com.example.mqtt.alarm.controller;

import com.example.mqtt.alarm.service.AlarmService;
import com.example.mqtt.alarm.api.dto.AlarmEvaluateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alarms")
public class AlarmController {
  private final AlarmService alarmService;

  public AlarmController(AlarmService alarmService) {
    this.alarmService = alarmService;
  }

  @PostMapping("/evaluate")
  public ResponseEntity<String> evaluate(@Valid @RequestBody AlarmEvaluateRequest request) {
    alarmService.evaluate(request.getDeviceId(), request.getRuleKey());
    return ResponseEntity.ok("ok");
  }
}
