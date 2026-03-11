package com.example.mqtt.deviceaccess.service;

import com.example.mqtt.telemetry.api.dto.DeviceTelemetryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class IngestService {
  private static final Logger log = LoggerFactory.getLogger(IngestService.class);

  public void handle(DeviceTelemetryDTO payload) {
    // TODO: 校验 deviceId/sign/msgId
    // TODO: 解析成统一 DTO
    // TODO: 更新 Redis 最新状态
    // TODO: 推送 Kafka
    log.info("Ingest telemetry deviceId={}, msgId={}", payload.getDeviceId(), payload.getMsgId());
  }
}
