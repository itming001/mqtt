package com.example.mqtt.deviceaccess.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
public class SignatureAuthFilter extends OncePerRequestFilter {
  private static final Logger log = LoggerFactory.getLogger(SignatureAuthFilter.class);

  private final SecurityProperties properties;
  private final DeviceSecretService deviceSecretService;
  private final SignatureValidator signatureValidator;
  private final StringRedisTemplate redisTemplate;

  public SignatureAuthFilter(SecurityProperties properties,
                             DeviceSecretService deviceSecretService,
                             SignatureValidator signatureValidator,
                             StringRedisTemplate redisTemplate) {
    this.properties = properties;
    this.deviceSecretService = deviceSecretService;
    this.signatureValidator = signatureValidator;
    this.redisTemplate = redisTemplate;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !request.getRequestURI().startsWith("/webhook/mqtt");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (!properties.isEnabled()) {
      filterChain.doFilter(request, response);
      return;
    }

    String deviceId = request.getHeader("X-Device-Id");
    String timestamp = request.getHeader("X-Timestamp");
    String nonce = request.getHeader("X-Nonce");
    String sign = request.getHeader("X-Sign");

    if (isBlank(deviceId) || isBlank(timestamp) || isBlank(nonce) || isBlank(sign)) {
      reject(response, "missing headers");
      return;
    }

    String secret = deviceSecretService.getSecret(deviceId);
    if (secret == null) {
      reject(response, "unknown device");
      return;
    }

    long ts;
    try {
      ts = Long.parseLong(timestamp);
    } catch (NumberFormatException e) {
      reject(response, "invalid timestamp");
      return;
    }

    long now = Instant.now().getEpochSecond();
    long skew = Math.abs(now - ts);
    if (skew > properties.getMaxSkewSeconds()) {
      reject(response, "timestamp skew");
      return;
    }

    String nonceKey = "nonce:" + deviceId + ":" + nonce;
    Boolean firstSeen = redisTemplate.opsForValue().setIfAbsent(
        nonceKey,
        "1",
        properties.getMaxSkewSeconds(),
        TimeUnit.SECONDS
    );
    if (Boolean.FALSE.equals(firstSeen)) {
      reject(response, "replay detected");
      return;
    }

    byte[] bodyBytes = StreamUtils.copyToByteArray(request.getInputStream());
    String body = new String(bodyBytes, StandardCharsets.UTF_8);
    String payload = signatureValidator.buildPayload(deviceId, timestamp, nonce, body);
    if (!signatureValidator.verify(secret, payload, sign)) {
      reject(response, "signature mismatch");
      return;
    }

    CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(request, bodyBytes);
    filterChain.doFilter(cachedRequest, response);
  }

  private void reject(HttpServletResponse response, String reason) throws IOException {
    log.warn("Signature auth failed: {}", reason);
    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.getWriter().write("unauthorized");
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
