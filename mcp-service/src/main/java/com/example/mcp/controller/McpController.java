package com.example.mcp.controller;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpController {

    private static final Logger log = LoggerFactory.getLogger(McpController.class);
    private final Random random = new Random();

    @PostMapping(value = "/mcp/order/submit", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> submitOrder(@RequestBody Map<String, Object> body) {
        log.info("Mock MCP received order: {}", body);
        return Map.of(
            "status", "RECEIVED",
            "message", "Order registered successfully",
            "mcpOrderId", UUID.randomUUID().toString()
        );
    }

    @PostMapping(value = "/mcp/service/provision", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> provisionService(@RequestBody Map<String, Object> body) {
        log.info("Mock MCP received provision: {}", body);
        return Map.of(
            "status", "ACCEPTED",
            "message", "Provisioning accepted",
            "provisioningId", UUID.randomUUID().toString()
        );
    }

    @PostMapping(value = "/fiber/availability/check", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> checkAvailability(@RequestBody Map<String, Object> body) {
        log.info("Mock Fiber availability check: {}", body);
        boolean available = random.nextDouble() <= 0.8;
        if (available) {
            return Map.of(
                "available", true,
                "reason", "OK",
                "additionalData", Map.of(
                    "oltId", "OLT-1",
                    "portId", "1/1/1",
                    "profile", "STANDARD"
                )
            );
        }
        return Map.of(
            "available", false,
            "reason", "No fiber slot",
            "additionalData", Map.of()
        );
    }
}
