package com.example.mqtt.openapi.client;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "command-service")
public interface CommandClient {
  @PostMapping("/commands")
  String create(@RequestBody CommandRequestDTO request);
}
