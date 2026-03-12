package com.example.mqtt.appapi.client;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "command-core")
public interface CommandClient {
  @PostMapping("/commands")
  String create(@RequestBody CommandRequestDTO request);
}
