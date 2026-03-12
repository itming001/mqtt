package com.example.mqtt.openapi.nlu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class LlmNluService implements NluService {
  private static final Logger log = LoggerFactory.getLogger(LlmNluService.class);

  @Value("${llm.enabled:false}")
  private boolean enabled;

  @Value("${llm.endpoint:}")
  private String endpoint;

  @Value("${llm.api-key:}")
  private String apiKey;

  private final RestTemplate restTemplate = new RestTemplate();

  @Override
  public NluResult parse(String text) {
    if (!enabled) {
      NluResult result = new NluResult();
      result.setAction("UNKNOWN");
      result.setConfidence(0.0);
      result.setReplyText("LLM disabled");
      return result;
    }
    if (endpoint == null || endpoint.isBlank()) {
      throw new IllegalStateException("LLM endpoint not configured");
    }

    Map<String, Object> req = new HashMap<>();
    req.put("text", text);
    req.put("task", "extract_intent");
    req.put("schema", "OPEN_LIGHT|CLOSE_LIGHT|LOCK|UNLOCK");

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    if (apiKey != null && !apiKey.isBlank()) {
      headers.set("Authorization", "Bearer " + apiKey);
    }

    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(req, headers);
    Map<?, ?> resp = restTemplate.postForObject(endpoint, entity, Map.class);
    if (resp == null) {
      throw new IllegalStateException("LLM response empty");
    }

    NluResult result = new NluResult();
    Object action = resp.get("action");
    Object confidence = resp.get("confidence");
    Object reply = resp.get("replyText");

    result.setAction(action == null ? "UNKNOWN" : String.valueOf(action));
    result.setConfidence(confidence == null ? 0.0 : Double.parseDouble(String.valueOf(confidence)));
    result.setReplyText(reply == null ? "" : String.valueOf(reply));

    log.info("LLM NLU action={}, confidence={}", result.getAction(), result.getConfidence());
    return result;
  }
}
