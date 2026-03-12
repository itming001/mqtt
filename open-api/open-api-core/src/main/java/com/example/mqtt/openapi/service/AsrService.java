package com.example.mqtt.openapi.service;

public interface AsrService {
  String transcribe(String audioBase64, String lang);
}
