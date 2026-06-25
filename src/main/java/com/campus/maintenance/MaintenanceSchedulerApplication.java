package com.campus.maintenance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Main entry point for the Campus Maintenance Scheduler application.
 *
 * <p>This Spring Boot application provides a RESTful API for scheduling
 * and managing campus maintenance tasks. It integrates with external
 * maintenance and notification services to coordinate work orders.</p>
 *
 * @author Campus Engineering Team
 * @version 1.0.0
 */
@Slf4j
@SpringBootApplication
public class MaintenanceSchedulerApplication {

    /**
     * Application entry point. Starts the Spring Boot embedded server
     * and logs key startup information including access URLs.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(MaintenanceSchedulerApplication.class);
        Environment env = app.run(args).getEnvironment();
        logStartupInfo(env);
    }

    /**
     * Logs startup information including application name, active profiles,
     * and access URLs for the API and Swagger UI.
     *
     * @param env the Spring environment containing configuration properties
     */
    private static void logStartupInfo(Environment env) {
        String protocol = "http";
        String serverPort = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/");
        String hostAddress = "localhost";

        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("Unable to determine host address, using localhost: {}", e.getMessage());
        }

        String[] activeProfiles = env.getActiveProfiles();
        String profiles = activeProfiles.length > 0
                ? String.join(", ", activeProfiles)
                : "default";

        log.info("""
                
                ----------------------------------------------------------
                  Application '{}' is running!
                  Profile(s):   {}
                  Local:        {}://localhost:{}{}
                  External:     {}://{}:{}{}
                  Swagger UI:   {}://localhost:{}{}/swagger-ui.html
                  API Docs:     {}://localhost:{}{}/v3/api-docs
                  Actuator:     {}://localhost:{}{}/actuator
                ----------------------------------------------------------
                """,
                env.getProperty("spring.application.name", "maintenance-scheduler"),
                profiles,
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath,
                protocol, serverPort, contextPath,
                protocol, serverPort, contextPath,
                protocol, serverPort, contextPath
        );
    }
}
