package com.example.mqtt.openapi.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "asr.aliyun")
public class AliyunAsrProperties {
  private boolean enabled = false;
  private String accessKeyId;
  private String accessKeySecret;
  private String appKey;
  private String endpoint = "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1";
  private int sampleRate = 16000;
  private String format = "pcm";

  public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean enabled) { this.enabled = enabled; }
  public String getAccessKeyId() { return accessKeyId; }
  public void setAccessKeyId(String accessKeyId) { this.accessKeyId = accessKeyId; }
  public String getAccessKeySecret() { return accessKeySecret; }
  public void setAccessKeySecret(String accessKeySecret) { this.accessKeySecret = accessKeySecret; }
  public String getAppKey() { return appKey; }
  public void setAppKey(String appKey) { this.appKey = appKey; }
  public String getEndpoint() { return endpoint; }
  public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
  public int getSampleRate() { return sampleRate; }
  public void setSampleRate(int sampleRate) { this.sampleRate = sampleRate; }
  public String getFormat() { return format; }
  public void setFormat(String format) { this.format = format; }
}
