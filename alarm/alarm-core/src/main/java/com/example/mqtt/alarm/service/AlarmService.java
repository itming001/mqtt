package com.example.mqtt.alarm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AlarmService {
  private static final Logger log = LoggerFactory.getLogger(AlarmService.class);

  public void evaluate(String deviceId, String ruleKey) {
    // TODO: 规则匹配、生成告警、通知
    log.info("Alarm evaluation deviceId={}, ruleKey={}", deviceId, ruleKey);
  }
}
