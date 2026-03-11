package com.example.mqtt.telemetry.service;

import com.example.mqtt.telemetry.api.dto.DeviceTelemetryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TelemetryService {
  private static final Logger log = LoggerFactory.getLogger(TelemetryService.class);

  public void handle(DeviceTelemetryDTO dto) {
    // TODO: 时序数据入库
    // TODO: 最新状态更新
    log.info("Telemetry handled deviceId={}, msgId={}", dto.getDeviceId(), dto.getMsgId());
  }
}
