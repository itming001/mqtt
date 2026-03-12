package com.example.mqtt.openapi.client;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import com.example.mqtt.command.api.dto.CommandResultDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "command-core")
public interface CommandClient {
  @PostMapping("/commands")
  String create(@RequestBody CommandRequestDTO request);

  @GetMapping("/commands/{commandId}/wait")
  CommandResultDTO waitResult(@PathVariable("commandId") String commandId,
                              @RequestParam("timeoutMs") Long timeoutMs);
}
