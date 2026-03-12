package com.example.mqtt.openapi.service;

import com.alibaba.nls.client.NlsClient;
import com.alibaba.nls.client.protocol.InputFormatEnum;
import com.alibaba.nls.client.protocol.SampleRateEnum;
import com.alibaba.nls.client.protocol.asr.SpeechRecognizer;
import com.alibaba.nls.client.protocol.asr.SpeechRecognizerListener;
import com.alibaba.nls.client.protocol.asr.SpeechRecognizerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AliyunAsrService implements AsrService {
  private static final Logger log = LoggerFactory.getLogger(AliyunAsrService.class);

  private final AliyunAsrProperties properties;
  private final AliyunNlsClientProvider clientProvider;

  public AliyunAsrService(AliyunAsrProperties properties, AliyunNlsClientProvider clientProvider) {
    this.properties = properties;
    this.clientProvider = clientProvider;
  }

  @Override
  public String transcribe(String audioBase64, String lang) {
    if (!properties.isEnabled()) {
      log.warn("Aliyun ASR disabled");
      return "";
    }
    if (audioBase64 == null || audioBase64.isBlank()) {
      return "";
    }

    byte[] audioBytes = Base64.getDecoder().decode(audioBase64.getBytes(StandardCharsets.UTF_8));
    NlsClient client = clientProvider.getClient();

    AtomicReference<String> textRef = new AtomicReference<>("");
    AtomicReference<Exception> errorRef = new AtomicReference<>();
    CountDownLatch latch = new CountDownLatch(1);

    SpeechRecognizerListener listener = new SpeechRecognizerListener() {
      @Override
      public void onRecognitionCompleted(SpeechRecognizerResponse response) {
        if (response != null) {
          textRef.set(response.getRecognizedText());
        }
        latch.countDown();
      }

      @Override
      public void onTaskFailed(SpeechRecognizerResponse response) {
        latch.countDown();
      }

      @Override
      public void onAsrError(SpeechRecognizerResponse response) {
        latch.countDown();
      }

      @Override
      public void onFail(Exception e) {
        errorRef.set(e);
        latch.countDown();
      }
    };

    SpeechRecognizer recognizer = new SpeechRecognizer(client, listener);
    try {
      recognizer.setAppKey(properties.getAppKey());
      recognizer.setFormat(InputFormatEnum.PCM);
      recognizer.setSampleRate(SampleRateEnum.SAMPLE_RATE_16K);
      recognizer.setEnablePunctuation(true);
      recognizer.setEnableIntermediateResult(false);
      recognizer.start();
      recognizer.send(audioBytes, audioBytes.length);
      recognizer.stop();

      boolean ok = latch.await(15, TimeUnit.SECONDS);
      if (!ok) {
        return "";
      }

      if (errorRef.get() != null) {
        throw new IllegalStateException("Aliyun ASR failed", errorRef.get());
      }
      return textRef.get();
    } catch (Exception e) {
      throw new IllegalStateException("Aliyun ASR error", e);
    } finally {
      recognizer.close();
    }
  }
}
