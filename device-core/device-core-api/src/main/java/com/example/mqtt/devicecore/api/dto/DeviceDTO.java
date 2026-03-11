package com.example.mqtt.devicecore.api.dto;

public class DeviceDTO {
  private String deviceId;
  private String productKey;
  private String status;

  public String getDeviceId() { return deviceId; }
  public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
  public String getProductKey() { return productKey; }
  public void setProductKey(String productKey) { this.productKey = productKey; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
}
