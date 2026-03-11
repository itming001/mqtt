package com.example.mqtt.alarm.api.dto;

import jakarta.validation.constraints.NotBlank;

public class AlarmEvaluateRequest {
  @NotBlank
  private String deviceId;
  @NotBlank
  private String ruleKey;

  public String getDeviceId() { return deviceId; }
  public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
  public String getRuleKey() { return ruleKey; }
  public void setRuleKey(String ruleKey) { this.ruleKey = ruleKey; }
}
