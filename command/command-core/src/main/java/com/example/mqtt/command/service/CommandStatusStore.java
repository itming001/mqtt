package com.example.mqtt.command.service;

import com.example.mqtt.command.api.dto.CommandResultDTO;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class CommandStatusStore {
  private final Map<String, CommandResultDTO> statusMap = new ConcurrentHashMap<>();
  private final Map<String, CompletableFuture<CommandResultDTO>> waiters = new ConcurrentHashMap<>();

  public void init(String commandId) {
    CommandResultDTO result = new CommandResultDTO();
    result.setCommandId(commandId);
    result.setStatus("PENDING");
    statusMap.put(commandId, result);
    waiters.put(commandId, new CompletableFuture<>());
  }

  public void complete(String commandId, String status, String message) {
    CommandResultDTO result = new CommandResultDTO();
    result.setCommandId(commandId);
    result.setStatus(status);
    result.setMessage(message);
    statusMap.put(commandId, result);

    CompletableFuture<CommandResultDTO> future = waiters.get(commandId);
    if (future != null && !future.isDone()) {
      future.complete(result);
    }
  }

  public CommandResultDTO get(String commandId) {
    return statusMap.get(commandId);
  }

  public CommandResultDTO await(String commandId, long timeoutMs) {
    try {
      CompletableFuture<CommandResultDTO> future = waiters.get(commandId);
      if (future == null) {
        CommandResultDTO result = statusMap.get(commandId);
        if (result != null) {
          return result;
        }
        CommandResultDTO unknown = new CommandResultDTO();
        unknown.setCommandId(commandId);
        unknown.setStatus("UNKNOWN");
        unknown.setMessage("command not found");
        return unknown;
      }
      return future.get(timeoutMs, TimeUnit.MILLISECONDS);
    } catch (Exception e) {
      CommandResultDTO result = statusMap.get(commandId);
      if (result != null) {
        return result;
      }
      CommandResultDTO timeout = new CommandResultDTO();
      timeout.setCommandId(commandId);
      timeout.setStatus("TIMEOUT");
      timeout.setMessage("command timeout");
      return timeout;
    }
  }
}
