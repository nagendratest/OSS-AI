package com.example.provisioning.client;

import com.example.provisioning.domain.ProvisioningDetails;
import com.example.provisioning.domain.ServiceMcpResponse;

public interface ServiceMcpClient {

    ServiceMcpResponse provision(ProvisioningDetails details);
}
