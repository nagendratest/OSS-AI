package com.example.provisioning.controller;

import com.example.provisioning.domain.ProvisioningResult;
import com.example.provisioning.domain.ServiceOrder;
import com.example.provisioning.service.NlpOrderInterpreter;
import com.example.provisioning.service.ServiceProvisioningAgent;
import com.example.provisioning.service.UserRequestLoggingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/service-orders")
public class ServiceOrderController {

    private final ServiceProvisioningAgent provisioningAgent;
    private final UserRequestLoggingService loggingService;
    private final NlpOrderInterpreter nlpInterpreter;
    private final ObjectMapper objectMapper;

    public ServiceOrderController(ServiceProvisioningAgent provisioningAgent,
                                  UserRequestLoggingService loggingService,
                                  NlpOrderInterpreter nlpInterpreter,
                                  ObjectMapper objectMapper) {
        this.provisioningAgent = provisioningAgent;
        this.loggingService = loggingService;
        this.nlpInterpreter = nlpInterpreter;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/provision")
    public ResponseEntity<ProvisioningResult> provision(@RequestHeader(value = "X-Session-Id", required = false) String sessionId,
                                                        @Valid @RequestBody ServiceOrder order) throws JsonProcessingException {
        String resolvedSession = Optional.ofNullable(sessionId).orElse(UUID.randomUUID().toString());
        MDC.put("sessionId", resolvedSession);
        String payload = objectMapper.writeValueAsString(order);
        loggingService.logRequest(resolvedSession, "JSON_ORDER", payload);
        ProvisioningResult result = provisioningAgent.handle(order);
        HttpStatus status = result.success() ? HttpStatus.OK : HttpStatus.CONFLICT;
        return new ResponseEntity<>(result, status);
    }

    @PostMapping(value = "/provision-from-text", consumes = "text/plain")
    public ResponseEntity<ProvisioningResult> provisionFromText(@RequestHeader(value = "X-Session-Id", required = false) String sessionId,
                                                                @RequestBody String body) {
        String resolvedSession = Optional.ofNullable(sessionId).orElse(UUID.randomUUID().toString());
        MDC.put("sessionId", resolvedSession);
        loggingService.logRequest(resolvedSession, "TEXT_ORDER", body);
        ServiceOrder order = nlpInterpreter.interpret(body);
        ProvisioningResult result = provisioningAgent.handle(order);
        HttpStatus status = result.success() ? HttpStatus.OK : HttpStatus.CONFLICT;
        return new ResponseEntity<>(result, status);
    }
}
