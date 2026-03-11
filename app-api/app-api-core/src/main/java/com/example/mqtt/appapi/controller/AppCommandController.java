package com.example.mqtt.appapi.controller;

import com.example.mqtt.appapi.client.CommandClient;
import com.example.mqtt.command.api.dto.CommandRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app")
public class AppCommandController {
  private final CommandClient commandClient;

  public AppCommandController(CommandClient commandClient) {
    this.commandClient = commandClient;
  }

  @PostMapping("/commands")
  public ResponseEntity<String> createCommand(@Valid @RequestBody CommandRequestDTO request) {
    return ResponseEntity.ok(commandClient.create(request));
  }
}
