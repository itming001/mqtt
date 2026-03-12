package com.example.mqtt.command.service;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CommandService {
  private static final Logger log = LoggerFactory.getLogger(CommandService.class);

  private final CommandStatusStore statusStore;

  public CommandService(CommandStatusStore statusStore) {
    this.statusStore = statusStore;
  }

  public String create(CommandRequestDTO request) {
    // TODO: 校验设备在线状态
    // TODO: 保存指令记录
    // TODO: 发布 MQTT 指令
    String commandId = UUID.randomUUID().toString();
    statusStore.init(commandId);
    log.info("Command created deviceId={}, commandType={}, commandId={}",
        request.getDeviceId(), request.getCommandType(), commandId);
    return commandId;
  }

  public void handleReceipt(String commandId, String result, String message) {
    // TODO: 更新指令状态/超时重试
    String status = "SUCCESS".equalsIgnoreCase(result) ? "SUCCESS" : "FAILED";
    statusStore.complete(commandId, status, message);
    log.info("Command receipt commandId={}, result={}, message={}", commandId, result, message);
  }
}
