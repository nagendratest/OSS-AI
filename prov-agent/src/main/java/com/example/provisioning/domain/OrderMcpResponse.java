package com.example.provisioning.domain;

public record OrderMcpResponse(
    String status,
    String message,
    String mcpOrderId
) {
}
