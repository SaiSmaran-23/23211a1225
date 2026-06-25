package com.campus.maintenance.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger configuration for the Campus Maintenance Scheduler API.
 *
 * <p>Provides a fully configured OpenAPI specification bean that powers the
 * Swagger UI available at {@code /swagger-ui.html}.</p>
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    /**
     * Builds the OpenAPI specification with title, description, version,
     * contact information, license, and server URLs.
     *
     * @return a fully configured OpenAPI instance
     */
    @Bean
    public OpenAPI maintenanceSchedulerOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .externalDocs(externalDocumentation())
                .servers(apiServers());
    }

    /**
     * Constructs the API metadata including title, description, version,
     * contact details, and license information.
     *
     * @return the configured Info object
     */
    private Info apiInfo() {
        return new Info()
                .title("Campus Maintenance Scheduler API")
                .description("""
                        RESTful API for the Campus Maintenance Scheduler system.
                        
                        This API provides endpoints to schedule, track, and manage
                        campus maintenance tasks. It integrates with external maintenance
                        and notification services to coordinate work orders across
                        campus facilities.
                        
                        ## Features
                        - Maintenance task scheduling and management
                        - Integration with external task and notification services
                        - Health monitoring and metrics via Spring Boot Actuator
                        - Prometheus-compatible metrics endpoint
                        """)
                .version("1.0.0")
                .contact(apiContact())
                .license(apiLicense());
    }

    /**
     * Provides contact information for the API maintainers.
     *
     * @return the configured Contact object
     */
    private Contact apiContact() {
        return new Contact()
                .name("Campus Engineering Team")
                .email("engineering@campus.com")
                .url("https://campus.com/engineering");
    }

    /**
     * Specifies the license under which the API is published.
     *
     * @return the configured License object
     */
    private License apiLicense() {
        return new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0");
    }

    /**
     * Defines links to external documentation.
     *
     * @return the configured ExternalDocumentation object
     */
    private ExternalDocumentation externalDocumentation() {
        return new ExternalDocumentation()
                .description("Campus Maintenance Scheduler - Full Documentation")
                .url("https://docs.campus.com/maintenance-scheduler");
    }

    /**
     * Lists the server environments where this API is accessible.
     *
     * @return a list of configured Server objects
     */
    private List<Server> apiServers() {
        Server localServer = new Server()
                .url("http://localhost:" + serverPort)
                .description("Local Development Server");

        Server stagingServer = new Server()
                .url("https://staging-api.campus.com")
                .description("Staging Server");

        Server productionServer = new Server()
                .url("https://api.campus.com")
                .description("Production Server");

        return List.of(localServer, stagingServer, productionServer);
    }
}
