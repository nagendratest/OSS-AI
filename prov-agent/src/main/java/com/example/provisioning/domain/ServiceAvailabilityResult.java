package com.example.provisioning.domain;

import java.util.Map;

public record ServiceAvailabilityResult(
    boolean available,
    String reason,
    Map<String, String> additionalData
) {
}
