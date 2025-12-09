package com.example.provisioning.client;

import com.example.provisioning.domain.OrderMcpResponse;
import com.example.provisioning.domain.ServiceOrder;
import com.example.provisioning.exception.OrderMcpCommunicationException;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class OrderMcpClientImpl implements OrderMcpClient {

    private static final Logger log = LoggerFactory.getLogger(OrderMcpClientImpl.class);

    private final WebClient orderMcpWebClient;
    private final Timer orderMcpLatency;

    public OrderMcpClientImpl(WebClient orderMcpWebClient, Timer orderMcpLatency) {
        this.orderMcpWebClient = orderMcpWebClient;
        this.orderMcpLatency = orderMcpLatency;
    }

    @Override
    public OrderMcpResponse submitOrder(ServiceOrder order) {
        return orderMcpLatency.record(() -> {
            try {
                log.info("Submitting order {} to Order MCP", order.id());
                return orderMcpWebClient.post()
                    .uri("/mcp/order/submit")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(order)
                    .retrieve()
                    .bodyToMono(OrderMcpResponse.class)
                    .block();
            } catch (Exception e) {
                throw new OrderMcpCommunicationException("Failed to call Order MCP", e);
            }
        });
    }
}
