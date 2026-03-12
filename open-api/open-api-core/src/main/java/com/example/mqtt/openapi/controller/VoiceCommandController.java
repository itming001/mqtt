package com.example.mqtt.openapi.controller;

import com.example.mqtt.command.api.dto.CommandRequestDTO;
import com.example.mqtt.command.api.dto.CommandResultDTO;
import com.example.mqtt.openapi.api.dto.VoiceCommandRequest;
import com.example.mqtt.openapi.api.dto.VoiceCommandResponse;
import com.example.mqtt.openapi.client.CommandClient;
import com.example.mqtt.openapi.nlu.NluResult;
import com.example.mqtt.openapi.nlu.NluService;
import com.example.mqtt.openapi.service.AsrService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/open-api/voice")
public class VoiceCommandController {
    private final AsrService asrService;
    private final NluService nluService;
    private final CommandClient commandClient;

    public VoiceCommandController(AsrService asrService, NluService nluService, CommandClient commandClient) {
        this.asrService = asrService;
        this.nluService = nluService;
        this.commandClient = commandClient;
    }

    @PostMapping("/command")
    public ResponseEntity<VoiceCommandResponse> handle(@RequestBody VoiceCommandRequest request) {
        String text = request.getText();
        if ((text == null || text.isBlank()) && request.getAudioBase64() != null) {
            text = asrService.transcribe(request.getAudioBase64(), request.getLang());
        }

        NluResult nlu = nluService.parse(text);
        if ("UNKNOWN".equals(nlu.getAction())) {
            VoiceCommandResponse resp = new VoiceCommandResponse();
            resp.setStatus("FAILED");
            resp.setMessage("无法识别指令");
            resp.setText(text);
            return ResponseEntity.ok(resp);
        }

        CommandRequestDTO cmd = new CommandRequestDTO();
        cmd.setDeviceId(request.getDeviceId());
        cmd.setCommandType(nlu.getAction());
        cmd.setTimestamp(Instant.now());

        Map<String, Object> payload = new HashMap<>();
        payload.put("source", "voice");
        payload.put("text", text);
        cmd.setPayload(payload);

        String commandId = commandClient.create(cmd);

        long timeoutMs = request.getTimeoutMs() == null ? 10000L : request.getTimeoutMs();
        CommandResultDTO result = commandClient.waitResult(commandId, timeoutMs);

        VoiceCommandResponse resp = new VoiceCommandResponse();
        resp.setCommandId(commandId);
        resp.setStatus(result.getStatus());
        resp.setMessage(result.getMessage());
        resp.setText(text);
        return ResponseEntity.ok(resp);
    }
}
