package com.example.mqtt.command.api.dto;

public class CommandResultDTO {
  private String commandId;
  private String status;
  private String message;

  public String getCommandId() { return commandId; }
  public void setCommandId(String commandId) { this.commandId = commandId; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
}
