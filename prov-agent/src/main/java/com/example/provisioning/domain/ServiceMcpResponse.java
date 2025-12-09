package com.example.provisioning.domain;

public record ServiceMcpResponse(
    String status,
    String message,
    String provisioningId
) {
}
