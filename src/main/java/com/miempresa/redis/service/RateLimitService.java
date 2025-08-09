package com.miempresa.redis.service;

import com.miempresa.redis.dto.EndpointConfigDTO;
import com.miempresa.redis.util.UrlUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimitService {

  private final RedisTemplate<String, Object> redisTemplate;

  public RateLimitService(RedisTemplate<String, Object> redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  public boolean isAllowed(String endpoint, String clientIp) {
    // Asegurar que el endpoint siempre empiece con slash usando la utilidad
    String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);

    // Obtener configuración desde Redis en lugar de memoria
    EndpointConfigDTO config = getConfiguration(normalizedEndpoint);

    if (config == null || !config.isEnabled()) {
      System.out.println("No rate limiting applied - returning true");
      return true; // No rate limiting for this endpoint
    }

    String key = "rate-limit:" + normalizedEndpoint + ":" + clientIp;
    System.out.println("Redis key: " + key);

    // Get current count from Redis
    String currentCountStr = (String) redisTemplate.opsForValue().get(key);
    int currentCount = currentCountStr != null ? Integer.parseInt(currentCountStr) : 0;
    System.out.println("Current count: " + currentCount);

    if (currentCount >= config.getMaxRequests()) {
      System.out.println("Rate limit exceeded - returning false");
      return false; // Rate limit exceeded
    }

    // Increment count
    if (currentCount == 0) {
      // First request, set with expiration
      redisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(config.getTimeWindowSeconds()));
      System.out.println("First request - set count to 1 with TTL: " + config.getTimeWindowSeconds() + "s");
    } else {
      // Increment existing count
      redisTemplate.opsForValue().increment(key);
      System.out.println("Incremented count to: " + (currentCount + 1));
    }

    System.out.println("Request allowed - returning true");
    return true;
  }

  public void updateConfiguration(String endpoint, int maxRequests, int timeWindowSeconds, boolean enabled) {
    // Asegurar que el endpoint siempre empiece con slash usando la utilidad
    String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);

    // Clave para almacenar la configuración en Redis
    String configKey = "rate-limit:config:" + normalizedEndpoint;

    // Guardar configuración en Redis usando Hash
    redisTemplate.opsForHash().put(configKey, "maxRequests", String.valueOf(maxRequests));
    redisTemplate.opsForHash().put(configKey, "timeWindowSeconds", String.valueOf(timeWindowSeconds));
    redisTemplate.opsForHash().put(configKey, "enabled", String.valueOf(enabled));

    // Reset TTL for the config key
    redisTemplate.persist(configKey);

    if (!enabled) {
      // Clear existing rate limit data for this endpoint
      String pattern = "rate-limit:" + normalizedEndpoint + ":*";
      redisTemplate.delete(redisTemplate.keys(pattern));

      redisTemplate.expire(configKey, Duration.ofHours(24));
    }
  }

  public EndpointConfigDTO getConfiguration(String endpoint) {
    // Asegurar que el endpoint siempre empiece con slash usando la utilidad
    String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);

    // Clave para buscar la configuración en Redis
    String configKey = "rate-limit:config:" + normalizedEndpoint;

    // Verificar si existe la configuración en Redis
    if (!redisTemplate.hasKey(configKey)) {
      return null; // No hay configuración en Redis
    }

    // Leer configuración desde Redis
    Object maxRequestsObj = redisTemplate.opsForHash().get(configKey, "maxRequests");
    Object timeWindowSecondsObj = redisTemplate.opsForHash().get(configKey, "timeWindowSeconds");
    Object enabledObj = redisTemplate.opsForHash().get(configKey, "enabled");

    // Verificar que todos los campos estén presentes
    if (maxRequestsObj == null || timeWindowSecondsObj == null || enabledObj == null) {
      return null; // Configuración incompleta en Redis
    }

    // Crear objeto de configuración desde Redis
    EndpointConfigDTO config = EndpointConfigDTO.builder()
    		.maxRequests(Integer.parseInt((String) maxRequestsObj))
    		.timeWindowSeconds(Integer.parseInt((String) timeWindowSecondsObj))
    		.enabled(Boolean.parseBoolean((String) enabledObj))
    		.build();

    return config;
  }
}