package com.example.mqtt.command.controller;

import com.example.mqtt.command.api.dto.CommandReceiptDTO;
import com.example.mqtt.command.api.dto.CommandRequestDTO;
import com.example.mqtt.command.api.dto.CommandResultDTO;
import com.example.mqtt.command.service.CommandService;
import com.example.mqtt.command.service.CommandStatusStore;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/commands")
public class CommandController {
  private final CommandService commandService;
  private final CommandStatusStore statusStore;

  public CommandController(CommandService commandService, CommandStatusStore statusStore) {
    this.commandService = commandService;
    this.statusStore = statusStore;
  }

  @PostMapping
  public ResponseEntity<String> create(@Valid @RequestBody CommandRequestDTO request) {
    String commandId = commandService.create(request);
    return ResponseEntity.ok(commandId);
  }

  @PostMapping("/receipt")
  public ResponseEntity<String> receipt(@RequestParam String commandId,
                                        @RequestParam String result,
                                        @RequestParam(required = false) String message) {
    commandService.handleReceipt(commandId, result, message);
    return ResponseEntity.ok("ok");
  }

  @PostMapping("/receipt/json")
  public ResponseEntity<String> receiptJson(@RequestBody CommandReceiptDTO receipt) {
    commandService.handleReceipt(receipt.getCommandId(), receipt.getResult(), receipt.getMessage());
    return ResponseEntity.ok("ok");
  }

  @GetMapping("/{commandId}")
  public ResponseEntity<CommandResultDTO> get(@PathVariable String commandId) {
    CommandResultDTO result = statusStore.get(commandId);
    if (result == null) {
      CommandResultDTO notFound = new CommandResultDTO();
      notFound.setCommandId(commandId);
      notFound.setStatus("UNKNOWN");
      notFound.setMessage("command not found");
      return ResponseEntity.ok(notFound);
    }
    return ResponseEntity.ok(result);
  }

  @GetMapping("/{commandId}/wait")
  public ResponseEntity<CommandResultDTO> waitResult(@PathVariable String commandId,
                                                     @RequestParam(defaultValue = "10000") long timeoutMs) {
    return ResponseEntity.ok(statusStore.await(commandId, timeoutMs));
  }
}
