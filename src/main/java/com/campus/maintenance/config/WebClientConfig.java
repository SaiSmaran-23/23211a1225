package com.campus.maintenance.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Configuration class for WebClient beans used to communicate with external APIs.
 *
 * <p>Configures connection timeouts, read/write timeouts, default headers,
 * and request/response logging filters for all outbound HTTP calls.</p>
 */
@Slf4j
@Configuration
public class WebClientConfig {

    @Value("${external.api.connect-timeout-ms:5000}")
    private int connectTimeoutMs;

    @Value("${external.api.read-timeout-ms:10000}")
    private int readTimeoutMs;

    @Value("${external.api.write-timeout-ms:10000}")
    private int writeTimeoutMs;

    /**
     * Creates a pre-configured {@link WebClient} bean with timeout settings,
     * default headers, and request/response logging filters.
     *
     * @param webClientBuilder the auto-configured WebClient.Builder from Spring Boot
     * @return a fully configured WebClient instance
     */
    @Bean
    public WebClient webClient(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                .responseTimeout(Duration.ofMillis(readTimeoutMs))
                .doOnConnected(connection ->
                        connection
                                .addHandlerLast(new ReadTimeoutHandler(readTimeoutMs, TimeUnit.MILLISECONDS))
                                .addHandlerLast(new WriteTimeoutHandler(writeTimeoutMs, TimeUnit.MILLISECONDS))
                );

        return webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .filter(logRequest())
                .filter(logResponse())
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(2 * 1024 * 1024)) // 2 MB buffer
                .build();
    }

    /**
     * Creates an exchange filter function that logs outbound request details
     * including HTTP method and URI.
     *
     * @return an ExchangeFilterFunction for request logging
     */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            log.debug("WebClient Request: {} {}", clientRequest.method(), clientRequest.url());
            clientRequest.headers().forEach((name, values) ->
                    values.forEach(value -> log.trace("WebClient Request Header: {}={}", name, value))
            );
            return Mono.just(clientRequest);
        });
    }

    /**
     * Creates an exchange filter function that logs inbound response details
     * including the HTTP status code.
     *
     * @return an ExchangeFilterFunction for response logging
     */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            log.debug("WebClient Response: Status {}", clientResponse.statusCode());
            return Mono.just(clientResponse);
        });
    }
}
