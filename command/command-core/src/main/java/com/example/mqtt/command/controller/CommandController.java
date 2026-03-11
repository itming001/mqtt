package com.example.mqtt.command.controller;

import com.example.mqtt.command.service.CommandService;
import com.example.mqtt.command.api.dto.CommandRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/commands")
public class CommandController {
  private final CommandService commandService;

  public CommandController(CommandService commandService) {
    this.commandService = commandService;
  }

  @PostMapping
  public ResponseEntity<String> create(@Valid @RequestBody CommandRequestDTO request) {
    String commandId = commandService.create(request);
    return ResponseEntity.ok(commandId);
  }

  @PostMapping("/receipt")
  public ResponseEntity<String> receipt(@RequestParam String commandId, @RequestParam String result) {
    commandService.handleReceipt(commandId, result);
    return ResponseEntity.ok("ok");
  }
}
