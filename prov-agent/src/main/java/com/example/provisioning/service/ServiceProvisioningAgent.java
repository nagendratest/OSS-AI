package com.example.provisioning.service;

import com.example.provisioning.client.OrderMcpClient;
import com.example.provisioning.client.ServiceFiberClient;
import com.example.provisioning.client.ServiceMcpClient;
import com.example.provisioning.domain.ProvisioningDetails;
import com.example.provisioning.domain.ProvisioningResult;
import com.example.provisioning.domain.ServiceAvailabilityResult;
import com.example.provisioning.domain.ServiceOrder;
import com.example.provisioning.domain.ServiceOrderItem;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ServiceProvisioningAgent {

    private static final Logger log = LoggerFactory.getLogger(ServiceProvisioningAgent.class);

    private final OrderMcpClient orderMcpClient;
    private final ServiceMcpClient serviceMcpClient;
    private final ServiceFiberClient fiberClient;

    public ServiceProvisioningAgent(OrderMcpClient orderMcpClient,
                                    ServiceMcpClient serviceMcpClient,
                                    ServiceFiberClient fiberClient) {
        this.orderMcpClient = orderMcpClient;
        this.serviceMcpClient = serviceMcpClient;
        this.fiberClient = fiberClient;
    }

    public ProvisioningResult handle(ServiceOrder order) {
        log.info("Handling provisioning for order {}", order.id());
        var orderResponse = orderMcpClient.submitOrder(order);
        ServiceAvailabilityResult availability = fiberClient.checkAvailability(order);

        if (!availability.available()) {
            log.warn("Service unavailable for order {}: {}", order.id(), availability.reason());
            return ProvisioningResult.failed("SERVICE_UNAVAILABLE", availability.reason());
        }

        ServiceOrderItem firstItem = order.orderItem().getFirst();
        Map<String, String> params = availability.additionalData();
        ProvisioningDetails details = new ProvisioningDetails(
            order.id(),
            firstItem.service().serviceType(),
            order.customer().id(),
            params
        );

        var serviceResponse = serviceMcpClient.provision(details);
        log.info("Provisioned order {} with status {}", order.id(), serviceResponse.status());
        return ProvisioningResult.success("PROVISIONED", "Service provisioned successfully",
            orderResponse.status(), serviceResponse.status());
    }
}
