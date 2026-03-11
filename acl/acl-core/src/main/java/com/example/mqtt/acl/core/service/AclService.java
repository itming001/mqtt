package com.example.mqtt.acl.core.service;

import org.springframework.stereotype.Service;

@Service
public class AclService {
  public boolean allow(String deviceId, String topic, String action) {
    if (deviceId == null || topic == null || action == null) {
      return false;
    }
    String prefix = "iot/ebike/" + deviceId + "/";
    boolean isOwnTopic = topic.startsWith(prefix);
    if (!isOwnTopic) {
      return false;
    }
    if ("publish".equalsIgnoreCase(action)) {
      return topic.startsWith(prefix + "up/");
    }
    if ("subscribe".equalsIgnoreCase(action)) {
      return topic.startsWith(prefix + "down/");
    }
    return false;
  }
}
