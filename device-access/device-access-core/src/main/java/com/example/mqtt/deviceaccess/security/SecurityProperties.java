package com.example.mqtt.deviceaccess.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "security.signing")
public class SecurityProperties {
  private boolean enabled = true;
  private long maxSkewSeconds = 300;
  private Map<String, String> deviceSecrets = new HashMap<>();

  public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean enabled) { this.enabled = enabled; }

  public long getMaxSkewSeconds() { return maxSkewSeconds; }
  public void setMaxSkewSeconds(long maxSkewSeconds) { this.maxSkewSeconds = maxSkewSeconds; }

  public Map<String, String> getDeviceSecrets() { return deviceSecrets; }
  public void setDeviceSecrets(Map<String, String> deviceSecrets) { this.deviceSecrets = deviceSecrets; }
}
