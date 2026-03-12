package com.example.mqtt.command.api.dto;

public class CommandReceiptDTO {
  private String commandId;
  private String result;
  private String message;

  public String getCommandId() { return commandId; }
  public void setCommandId(String commandId) { this.commandId = commandId; }
  public String getResult() { return result; }
  public void setResult(String result) { this.result = result; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
}
