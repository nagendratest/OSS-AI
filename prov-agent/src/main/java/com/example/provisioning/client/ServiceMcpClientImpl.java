package com.example.provisioning.client;

import com.example.provisioning.domain.ProvisioningDetails;
import com.example.provisioning.domain.ServiceMcpResponse;
import com.example.provisioning.exception.ServiceMcpCommunicationException;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ServiceMcpClientImpl implements ServiceMcpClient {

    private static final Logger log = LoggerFactory.getLogger(ServiceMcpClientImpl.class);

    private final WebClient serviceMcpWebClient;
    private final Timer serviceMcpLatency;

    public ServiceMcpClientImpl(WebClient serviceMcpWebClient, Timer serviceMcpLatency) {
        this.serviceMcpWebClient = serviceMcpWebClient;
        this.serviceMcpLatency = serviceMcpLatency;
    }

    @Override
    public ServiceMcpResponse provision(ProvisioningDetails details) {
        return serviceMcpLatency.record(() -> {
            try {
                log.info("Provisioning service for order {}", details.orderId());
                return serviceMcpWebClient.post()
                    .uri("/mcp/service/provision")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(details)
                    .retrieve()
                    .bodyToMono(ServiceMcpResponse.class)
                    .block();
            } catch (Exception e) {
                throw new ServiceMcpCommunicationException("Failed to call Service MCP", e);
            }
        });
    }
}
