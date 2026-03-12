package com.example.mqtt.openapi.service;

import com.alibaba.nls.client.AccessToken;
import com.alibaba.nls.client.NlsClient;
import com.aliyuncs.exceptions.ClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class AliyunNlsClientProvider {
  private static final Logger log = LoggerFactory.getLogger(AliyunNlsClientProvider.class);
  private static final long REFRESH_BEFORE_SECONDS = 60;

  private final AliyunAsrProperties properties;
  private final AtomicReference<NlsClient> clientRef = new AtomicReference<>();
  private final AtomicReference<String> tokenRef = new AtomicReference<>();
  private final AtomicLong expireAtSeconds = new AtomicLong(0);

  public AliyunNlsClientProvider(AliyunAsrProperties properties) {
    this.properties = properties;
  }

  public synchronized NlsClient getClient() {
    String token = ensureToken();
    NlsClient client = clientRef.get();
    if (client == null) {
      client = new NlsClient(properties.getEndpoint(), token);
      clientRef.set(client);
    } else {
      client.setToken(token);
    }
    return client;
  }

  private String ensureToken() {
    long now = Instant.now().getEpochSecond();
    long expire = expireAtSeconds.get();
    if (tokenRef.get() != null && (expire - now) > REFRESH_BEFORE_SECONDS) {
      return tokenRef.get();
    }

    try {
      AccessToken token = new AccessToken(properties.getAccessKeyId(), properties.getAccessKeySecret());
      token.apply();
      tokenRef.set(token.getToken());
      expireAtSeconds.set(token.getExpireTime());
      log.info("Aliyun ASR token refreshed, expireAt={}", token.getExpireTime());
      return tokenRef.get();
    } catch (ClientException e) {
      throw new IllegalStateException("Aliyun ASR token fetch failed", e);
    }
  }
}
