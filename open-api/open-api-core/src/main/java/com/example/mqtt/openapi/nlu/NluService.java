package com.example.mqtt.openapi.nlu;

public interface NluService {
  NluResult parse(String text);
}
