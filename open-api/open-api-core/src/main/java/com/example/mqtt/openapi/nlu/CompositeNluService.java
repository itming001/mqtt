package com.example.mqtt.openapi.nlu;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class CompositeNluService implements NluService {
  private final LlmNluService llmNluService;
  private final RuleBasedNluService ruleBasedNluService;

  public CompositeNluService(LlmNluService llmNluService, RuleBasedNluService ruleBasedNluService) {
    this.llmNluService = llmNluService;
    this.ruleBasedNluService = ruleBasedNluService;
  }

  @Override
  public NluResult parse(String text) {
    NluResult llm = llmNluService.parse(text);
    if (llm.getAction() != null && !"UNKNOWN".equals(llm.getAction())) {
      return llm;
    }
    return ruleBasedNluService.parse(text);
  }
}
