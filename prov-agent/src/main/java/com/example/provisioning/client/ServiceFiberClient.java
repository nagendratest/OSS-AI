package com.example.provisioning.client;

import com.example.provisioning.domain.ServiceAvailabilityResult;
import com.example.provisioning.domain.ServiceOrder;

public interface ServiceFiberClient {

    ServiceAvailabilityResult checkAvailability(ServiceOrder order);
}
