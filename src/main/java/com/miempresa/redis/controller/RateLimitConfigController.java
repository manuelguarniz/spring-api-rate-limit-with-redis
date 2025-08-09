package com.miempresa.redis.controller;

import com.miempresa.redis.dto.EndpointConfigDTO;
import com.miempresa.redis.service.RateLimitService;
import com.miempresa.redis.util.UrlUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin")
public class RateLimitConfigController {

  private final RateLimitService rateLimitService;

  public RateLimitConfigController(RateLimitService rateLimitService) {
    this.rateLimitService = rateLimitService;
  }

  @PostMapping("/rate-limit/config")
  public ResponseEntity<Map<String, Object>> updateRateLimitConfig(
      @RequestParam(name = "endpoint") String endpoint,
      @RequestParam(name = "maxRequests") int maxRequests,
      @RequestParam(name = "timeWindowSeconds") int timeWindowSeconds,
      @RequestParam(name = "enabled", defaultValue = "true") boolean enabled) {

    String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);

    rateLimitService.updateConfiguration(normalizedEndpoint, maxRequests, timeWindowSeconds, enabled);

    Map<String, Object> response = new HashMap<>();
    response.put("message", "Rate limit configuration upserted successfully");
    response.put("endpoint", normalizedEndpoint);
    response.put("maxRequests", maxRequests);
    response.put("timeWindowSeconds", timeWindowSeconds);
    response.put("enabled", enabled);

    return ResponseEntity.ok(response);
  }

  @GetMapping("/rate-limit/config/**")
  public ResponseEntity<Map<String, Object>> getRateLimitConfig(HttpServletRequest request) {
    // Extraer el endpoint desde la URL completa
    String requestURI = request.getRequestURI();
    String basePath = "/api/admin/rate-limit/config/";
    String endpoint = requestURI.substring(requestURI.indexOf(basePath) + basePath.length());

    // Normalizar el endpoint para asegurar consistencia
    String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);

    EndpointConfigDTO config = rateLimitService.getConfiguration(normalizedEndpoint);

    Map<String, Object> response = new HashMap<>();
    response.put("endpoint", normalizedEndpoint);

    if (config != null) {
      response.put("maxRequests", config.getMaxRequests());
      response.put("timeWindowSeconds", config.getTimeWindowSeconds());
      response.put("enabled", config.isEnabled());
      response.put("message", "Configuration retrieved successfully");
    } else {
      response.put("message", "No configuration found for this endpoint");
    }

    return ResponseEntity.ok(response);
  }
}