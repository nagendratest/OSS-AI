package com.example.provisioning.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObservabilityConfig {

    @Bean
    public Timer orderMcpLatency(MeterRegistry registry) {
        return Timer.builder("mcp_order_latency").publishPercentileHistogram().register(registry);
    }

    @Bean
    public Timer serviceMcpLatency(MeterRegistry registry) {
        return Timer.builder("mcp_service_latency").publishPercentileHistogram().register(registry);
    }

    @Bean
    public Timer fiberAvailabilityLatency(MeterRegistry registry) {
        return Timer.builder("fiber_availability_latency").publishPercentileHistogram().register(registry);
    }
}
