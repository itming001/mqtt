package com.example.mqtt.telemetry.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.Map;

public class DeviceTelemetryDTO {
  @NotBlank
  private String deviceId;
  private String msgId;
  private Instant timestamp;
  private Map<String, Object> properties;
  private Location location;

  public static class Location {
    private Double lat;
    private Double lng;

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
  }

  public String getDeviceId() { return deviceId; }
  public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
  public String getMsgId() { return msgId; }
  public void setMsgId(String msgId) { this.msgId = msgId; }
  public Instant getTimestamp() { return timestamp; }
  public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
  public Map<String, Object> getProperties() { return properties; }
  public void setProperties(Map<String, Object> properties) { this.properties = properties; }
  public Location getLocation() { return location; }
  public void setLocation(Location location) { this.location = location; }
}
