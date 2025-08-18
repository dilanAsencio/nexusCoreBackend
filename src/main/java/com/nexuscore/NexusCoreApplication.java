package com.nexuscore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.sql.init.SqlInitializationAutoConfiguration;
import org.springframework.transaction.annotation.EnableTransactionManagement;


/**
 * Main application class for the NexusCore system.
 * 
 * This class serves as the entry point for the Spring Boot application and configures
 * the following features:
 * - Component scanning for the "com.nexuscore" package
 * - JPA auditing support for entity tracking
 * - Transaction management for database operations
 * 
 * The application uses the following Spring annotations:
 * @SpringBootApplication - Enables Spring Boot auto-configuration
 * @EnableTransactionManagement - Enables Spring's annotation-driven transaction management
 * 
 * @author Secure Core Consulting
 * @version 1.0
 */
@SpringBootApplication(
    scanBasePackages = "com.nexuscore",
    exclude = {
        SqlInitializationAutoConfiguration.class
    }
)
@EnableTransactionManagement
public class NexusCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusCoreApplication.class, args);
    }
}