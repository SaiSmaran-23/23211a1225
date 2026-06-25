package com.campus.maintenance.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;

/**
 * Configuration class for the {@link RestTemplate} bean used for synchronous
 * HTTP communication with external services.
 *
 * <p>Configures connection and read timeouts, default headers, and a
 * logging interceptor that records outgoing request/response details.</p>
 */
@Slf4j
@Configuration
public class RestTemplateConfig {

    @Value("${external.api.connect-timeout-ms:5000}")
    private int connectTimeoutMs;

    @Value("${external.api.read-timeout-ms:10000}")
    private int readTimeoutMs;

    /**
     * Creates a {@link RestTemplate} bean with timeout settings, default Accept
     * header, and a logging interceptor.
     *
     * @param restTemplateBuilder the auto-configured RestTemplateBuilder from Spring Boot
     * @return a fully configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return restTemplateBuilder
                .requestFactory(() -> requestFactory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .interceptors(Collections.singletonList(new LoggingInterceptor()))
                .build();
    }

    /**
     * HTTP request/response interceptor that logs method, URI, and response
     * status for every outgoing RestTemplate call.
     */
    private static class LoggingInterceptor implements ClientHttpRequestInterceptor {

        @Override
        public ClientHttpResponse intercept(
                HttpRequest request,
                byte[] body,
                ClientHttpRequestExecution execution) throws IOException {

            logRequest(request, body);
            ClientHttpResponse response = execution.execute(request, body);
            logResponse(response);
            return response;
        }

        /**
         * Logs details of the outgoing HTTP request.
         *
         * @param request the HTTP request being sent
         * @param body    the serialized request body
         */
        private void logRequest(HttpRequest request, byte[] body) {
            log.debug("RestTemplate Request: {} {} | Body size: {} bytes",
                    request.getMethod(),
                    request.getURI(),
                    body.length);
        }

        /**
         * Logs details of the received HTTP response.
         *
         * @param response the HTTP response received
         * @throws IOException if an I/O error occurs while reading status
         */
        private void logResponse(ClientHttpResponse response) throws IOException {
            log.debug("RestTemplate Response: Status {}",
                    response.getStatusCode());
        }
    }
}
