package com.example.provisioning.domain;

import java.util.Map;

public record ProvisioningDetails(
    String orderId,
    String serviceType,
    String customerId,
    Map<String, String> parameters
) {
}
