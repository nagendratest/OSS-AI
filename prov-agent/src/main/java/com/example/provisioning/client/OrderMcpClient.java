package com.example.provisioning.client;

import com.example.provisioning.domain.OrderMcpResponse;
import com.example.provisioning.domain.ServiceOrder;

public interface OrderMcpClient {

    OrderMcpResponse submitOrder(ServiceOrder order);
}
