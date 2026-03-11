package com.example.mqtt.devicecore.model;

public class Device {
  private Long id;
  private String deviceId;
  private String productKey;
  private String status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getDeviceId() { return deviceId; }
  public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
  public String getProductKey() { return productKey; }
  public void setProductKey(String productKey) { this.productKey = productKey; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
}
