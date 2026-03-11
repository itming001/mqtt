package com.example.mqtt.command.service;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CommandService {
  private static final Logger log = LoggerFactory.getLogger(CommandService.class);

  public String create(CommandRequestDTO request) {
    // TODO: 校验设备在线状态
    // TODO: 保存指令记录
    // TODO: 发布 MQTT 指令
    String commandId = UUID.randomUUID().toString();
    log.info("Command created deviceId={}, commandType={}, commandId={}",
        request.getDeviceId(), request.getCommandType(), commandId);
    return commandId;
  }

  public void handleReceipt(String commandId, String result) {
    // TODO: 更新指令状态/超时重试
    log.info("Command receipt commandId={}, result={}", commandId, result);
  }
}
