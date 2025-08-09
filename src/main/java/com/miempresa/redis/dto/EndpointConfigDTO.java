package com.miempresa.redis.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class EndpointConfigDTO {
    private int maxRequests = 5;
    private int timeWindowSeconds = 60;
    private boolean enabled = true;
}
