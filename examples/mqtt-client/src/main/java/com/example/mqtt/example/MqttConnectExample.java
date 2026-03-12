package com.example.mqtt.example;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

public class MqttConnectExample {
  public static void main(String[] args) throws Exception {
    // 基本参数
    String broker = env("MQTT_BROKER", "tcp://localhost:1883");
    String deviceId = env("DEVICE_ID", "dev001");
    String secret = env("DEVICE_SECRET", "secret-demo-001");

    // 签名参数
    String timestamp = String.valueOf(Instant.now().getEpochSecond());
    String nonce = UUID.randomUUID().toString().replace("-", "");
    String payload = deviceId + "\n" + timestamp + "\n" + nonce;
    String sign = hmacSha256Hex(secret, payload);

    // MQTT 连接
    String clientId = deviceId;
    MqttClient client = new MqttClient(broker, clientId, new MemoryPersistence());
    MqttConnectOptions options = new MqttConnectOptions();
    options.setCleanSession(true);
    options.setAutomaticReconnect(true);
    options.setUserName(deviceId);
    options.setPassword(sign.toCharArray());

    // 通过 username/password 以外的参数，可用 CONNECT 属性扩展或在 broker 侧解析
    // 这里演示：将 timestamp/nonce 放入客户端ID 或 topic 旁路也可，但推荐 broker 侧支持自定义字段

    client.connect(options);

    String upTopic = "iot/ebike/" + deviceId + "/up/property";
    String downTopic = "iot/ebike/" + deviceId + "/down/command";

    client.subscribe(downTopic, (topic, message) -> {
      System.out.println("[DOWN] " + topic + " -> " + new String(message.getPayload(), StandardCharsets.UTF_8));
    });

    String body = "{\"msgId\":\"" + UUID.randomUUID() + "\",\"timestamp\":" +
        Instant.now().getEpochSecond() + ",\"battery\":90,\"lat\":39.9,\"lng\":116.4}";

    MqttMessage mqttMessage = new MqttMessage(body.getBytes(StandardCharsets.UTF_8));
    mqttMessage.setQos(1);
    client.publish(upTopic, mqttMessage);

    System.out.println("Connected & published: " + upTopic);
  }

  private static String env(String key, String def) {
    String v = System.getenv(key);
    return v == null || v.isBlank() ? def : v;
  }

  private static String hmacSha256Hex(String secret, String data) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    StringBuilder sb = new StringBuilder();
    for (byte b : bytes) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }
}
