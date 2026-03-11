package com.example.mqtt.bridge.core.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqttClientConfig {
  @Value("${bridge.mqtt.broker}")
  private String broker;

  @Value("${bridge.mqtt.client-id}")
  private String clientId;

  @Value("${bridge.mqtt.username}")
  private String username;

  @Value("${bridge.mqtt.password}")
  private String password;

  @Bean
  public MqttClient mqttClient() throws Exception {
    MqttClient client = new MqttClient(broker, clientId, new MemoryPersistence());
    MqttConnectOptions options = new MqttConnectOptions();
    options.setAutomaticReconnect(true);
    options.setCleanSession(true);
    if (username != null && !username.isBlank()) {
      options.setUserName(username);
      options.setPassword(password == null ? new char[0] : password.toCharArray());
    }
    client.connect(options);
    return client;
  }
}
