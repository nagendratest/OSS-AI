package com.example.provisioning.client;

import com.example.provisioning.domain.ServiceAvailabilityResult;
import com.example.provisioning.domain.ServiceOrder;
import com.example.provisioning.exception.ServiceFiberCommunicationException;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ServiceFiberClientImpl implements ServiceFiberClient {

    private static final Logger log = LoggerFactory.getLogger(ServiceFiberClientImpl.class);

    private final WebClient fiberWebClient;
    private final Timer fiberAvailabilityLatency;

    public ServiceFiberClientImpl(WebClient fiberWebClient, Timer fiberAvailabilityLatency) {
        this.fiberWebClient = fiberWebClient;
        this.fiberAvailabilityLatency = fiberAvailabilityLatency;
    }

    @Override
    public ServiceAvailabilityResult checkAvailability(ServiceOrder order) {
        return fiberAvailabilityLatency.record(() -> {
            try {
                log.info("Checking fiber availability for order {}", order.id());
                return fiberWebClient.post()
                    .uri("/fiber/availability/check")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(order)
                    .retrieve()
                    .bodyToMono(ServiceAvailabilityResult.class)
                    .block();
            } catch (Exception e) {
                throw new ServiceFiberCommunicationException("Failed to call Fiber Availability", e);
            }
        });
    }
}
