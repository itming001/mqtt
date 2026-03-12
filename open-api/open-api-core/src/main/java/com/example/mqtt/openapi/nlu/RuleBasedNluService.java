package com.example.mqtt.openapi.nlu;

import org.springframework.stereotype.Service;

@Service
public class RuleBasedNluService implements NluService {
  @Override
  public NluResult parse(String text) {
    NluResult result = new NluResult();
    String t = text == null ? "" : text.trim();

    if (t.contains("打开") && (t.contains("车灯") || t.contains("大灯"))) {
      result.setAction("OPEN_LIGHT");
      result.setConfidence(0.9);
      result.setReplyText("正在打开车灯");
      return result;
    }
    if (t.contains("关闭") && (t.contains("车灯") || t.contains("大灯"))) {
      result.setAction("CLOSE_LIGHT");
      result.setConfidence(0.9);
      result.setReplyText("正在关闭车灯");
      return result;
    }
    if (t.contains("上锁") || (t.contains("锁") && t.contains("车"))) {
      result.setAction("LOCK");
      result.setConfidence(0.85);
      result.setReplyText("正在锁车");
      return result;
    }
    if (t.contains("解锁") || (t.contains("开") && t.contains("锁"))) {
      result.setAction("UNLOCK");
      result.setConfidence(0.85);
      result.setReplyText("正在解锁");
      return result;
    }

    result.setAction("UNKNOWN");
    result.setConfidence(0.2);
    result.setReplyText("未识别指令");
    return result;
  }
}
