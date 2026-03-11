package com.example.mqtt.bridge.core.service;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class KafkaToMqttBridge {
  private static final Logger log = LoggerFactory.getLogger(KafkaToMqttBridge.class);

  private final MqttClient mqttClient;

  public KafkaToMqttBridge(MqttClient mqttClient) {
    this.mqttClient = mqttClient;
  }

  @KafkaListener(topics = "${bridge.kafka.downlink-topic}", groupId = "bridge-core")
  public void onMessage(String payload) throws Exception {
    // payload 简化处理：topic|json
    int idx = payload.indexOf('|');
    if (idx <= 0) {
      log.warn("Invalid payload: {}", payload);
      return;
    }
    String topic = payload.substring(0, idx);
    String body = payload.substring(idx + 1);

    MqttMessage message = new MqttMessage(body.getBytes(StandardCharsets.UTF_8));
    message.setQos(1);
    mqttClient.publish(topic, message);
    log.info("Published to mqtt topic={}, size={}", topic, body.length());
  }
}
