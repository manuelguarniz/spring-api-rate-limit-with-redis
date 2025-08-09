package com.miempresa.redis.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TimeController {

  @GetMapping("/time")
  public ResponseEntity<Map<String, Object>> getCurrentTime() {
    Map<String, Object> response = new HashMap<>();

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    response.put("currentTime", now.format(formatter));
    response.put("timestamp", now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    response.put("timezone", "Local");
    response.put("message", "Current server time");

    return ResponseEntity.ok(response);
  }
}