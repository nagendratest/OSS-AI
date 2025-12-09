package com.example.provisioning.domain;

public record ProvisioningResult(
    boolean success,
    String status,
    String message,
    String orderMcpStatus,
    String serviceMcpStatus
) {
    public static ProvisioningResult failed(String status, String message) {
        return new ProvisioningResult(false, status, message, null, null);
    }

    public static ProvisioningResult success(String status, String message, String orderMcpStatus, String serviceMcpStatus) {
        return new ProvisioningResult(true, status, message, orderMcpStatus, serviceMcpStatus);
    }
}
