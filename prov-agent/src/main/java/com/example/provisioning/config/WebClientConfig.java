package com.example.provisioning.config;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient orderMcpWebClient(@Value("${order.mcp.base-url}") String baseUrl, WebClient.Builder builder) {
        return base(builder, baseUrl);
    }

    @Bean
    public WebClient serviceMcpWebClient(@Value("${service.mcp.base-url}") String baseUrl, WebClient.Builder builder) {
        return base(builder, baseUrl);
    }

    @Bean
    public WebClient fiberWebClient(@Value("${fiber.availability.base-url}") String baseUrl, WebClient.Builder builder) {
        return base(builder, baseUrl);
    }

    private WebClient base(WebClient.Builder builder, String baseUrl) {
        HttpClient client = HttpClient.create()
            .responseTimeout(Duration.ofSeconds(10))
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000);

        return builder
            .baseUrl(baseUrl)
            .exchangeStrategies(ExchangeStrategies.builder()
                .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                .build())
            .clientConnector(new ReactorClientHttpConnector(client))
            .build();
    }
}
