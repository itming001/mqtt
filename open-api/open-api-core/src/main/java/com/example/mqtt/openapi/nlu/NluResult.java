package com.example.mqtt.openapi.nlu;

public class NluResult {
  private String action;
  private double confidence;
  private String replyText;

  public String getAction() { return action; }
  public void setAction(String action) { this.action = action; }
  public double getConfidence() { return confidence; }
  public void setConfidence(double confidence) { this.confidence = confidence; }
  public String getReplyText() { return replyText; }
  public void setReplyText(String replyText) { this.replyText = replyText; }
}
