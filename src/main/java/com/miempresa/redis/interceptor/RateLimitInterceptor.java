package com.miempresa.redis.interceptor;

import com.miempresa.redis.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

  private final RateLimitService rateLimitService;

  public RateLimitInterceptor(RateLimitService rateLimitService) {
    this.rateLimitService = rateLimitService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws IOException {
    String requestURI = request.getRequestURI();
    String clientIp = getClientIpAddress(request);

    // Debug logging
    System.out.println("=== RateLimitInterceptor triggered ===");
    System.out.println("Request URI: " + requestURI);
    System.out.println("Client IP: " + clientIp);
    System.out.println("Handler: " + handler.getClass().getSimpleName());

    // Check if rate limiting is configured for this endpoint
    if (rateLimitService.isAllowed(requestURI, clientIp)) {
      System.out.println("Rate limit check: ALLOWED");
      return true;
    } else {
      System.out.println("Rate limit check: BLOCKED");
      // Rate limit exceeded - return 409 Conflict
      response.setStatus(HttpStatus.CONFLICT.value());
      response.setContentType("application/json");

      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("error", "Rate limit exceeded");
      errorResponse.put("message", "Too many requests for this endpoint");
      errorResponse.put("endpoint", requestURI);
      errorResponse.put("clientIp", clientIp);

      response.getWriter().write(convertToJson(errorResponse));
      return false;
    }
  }

  private String getClientIpAddress(HttpServletRequest request) {
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
      return xForwardedFor.split(",")[0].trim();
    }

    String xRealIp = request.getHeader("X-Real-IP");
    if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
      return xRealIp;
    }

    return request.getRemoteAddr();
  }

  private String convertToJson(Map<String, Object> map) {
    StringBuilder json = new StringBuilder("{");
    boolean first = true;
    for (Map.Entry<String, Object> entry : map.entrySet()) {
      if (!first) {
        json.append(",");
      }
      json.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
      first = false;
    }
    json.append("}");
    return json.toString();
  }
}