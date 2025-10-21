package com.nexuscore.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI (Swagger) configuration for NexusCore Academic platform.
 * 
 * This configuration sets up comprehensive API documentation including:
 * - API metadata and versioning information
 * - JWT authentication security scheme
 * - Contact and license information
 * - Server configurations for different environments
 * - Global security requirements
 * 
 * The documentation is available at:
 * - Swagger UI: /swagger-ui.html
 * - OpenAPI JSON: /v3/api-docs
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Configuration
public class OpenApiConfig {

        @Value("${nexuscore.api.version:1.0.0}")
        private String apiVersion;

        @Value("${nexuscore.api.title:NexusCore Académico API}")
        private String apiTitle;

        @Value("${nexuscore.api.description:Comprehensive academic management platform API}")
        private String apiDescription;

        @Value("${nexuscore.api.contact.name:NexusCore Development Team}")
        private String contactName;

        @Value("${nexuscore.api.contact.email:developers@nexuscore.com}")
        private String contactEmail;

        @Value("${nexuscore.api.contact.url:https://www.nexuscore.com}")
        private String contactUrl;

        @Value("${nexuscore.api.license.name:Proprietary}")
        private String licenseName;

        @Value("${nexuscore.api.license.url:https://www.nexuscore.com/license}")
        private String licenseUrl;

        @Value("${server.port:8080}")
        private String serverPort;

        /**
         * Main OpenAPI configuration bean.
         * 
         * Configures the complete OpenAPI specification including API information,
         * security schemes, and server definitions.
         * 
         * @return OpenAPI configured OpenAPI specification
         */
        @Bean
        public OpenAPI nexusCoreOpenAPI() {
                return new OpenAPI()
                                .info(createApiInfo())
                                .servers(createServerList())
                                .components(createComponents())
                                .addSecurityItem(createSecurityRequirement());
        }

        /**
         * Creates API information metadata.
         * 
         * @return Info API information object
         */
        private Info createApiInfo() {
                return new Info()
                                .title(apiTitle)
                                .description(apiDescription)
                                .version(apiVersion)
                                .contact(createContact())
                                .license(createLicense());
        }

        /**
         * Creates contact information for the API.
         * 
         * @return Contact contact information
         */
        private Contact createContact() {
                return new Contact()
                                .name(contactName)
                                .email(contactEmail)
                                .url(contactUrl);
        }

        /**
         * Creates license information for the API.
         * 
         * @return License license information
         */
        private License createLicense() {
                return new License()
                                .name(licenseName)
                                .url(licenseUrl);
        }

        /**
         * Creates list of servers for different environments.
         * 
         * @return List<Server> list of server configurations
         */
        private List<Server> createServerList() {
                Server localDemoWitouthDashServer = new Server()
                                .url("http://democolegio.localhost:" + serverPort)
                                .description("Local demo without dash tenant via subdomain");

                Server localDemo = new Server()
                                .url("http://demo-colegio.localhost:" + serverPort)
                                .description("Local demo tenant via subdomain");

                Server developmentServerSH = new Server()
                                .url("http://144.91.124.50:" + serverPort)
                                .description("Development server - SH");

                Server developmentServer = new Server()
                        .url("http://desktop-fr9saee.tail0d85c9.ts.net:" + serverPort)
                        .description("Development server");

                Server stagingServer = new Server()
                                .url("https://api-staging.nexuscore.com")
                                .description("Staging server");

                Server productionServer = new Server()
                                .url("https://api.nexuscore.com")
                                .description("Production server");

                return List.of(localDemoWitouthDashServer, localDemo, developmentServer, developmentServerSH, stagingServer,
                                productionServer);
        }

        /**
         * Creates OpenAPI components including security schemes.
         * 
         * @return Components configured components with security schemes
         */
        private Components createComponents() {
                return new Components()
                                .addSecuritySchemes("bearerAuth", createJwtSecurityScheme())
                                .addSecuritySchemes("tenantHeader", createTenantSecurityScheme());
        }

        /**
         * Creates JWT Bearer token security scheme.
         * 
         * @return SecurityScheme JWT security scheme configuration
         */
        private SecurityScheme createJwtSecurityScheme() {
                return new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Bearer token authentication. Format: Bearer {token}");
        }

        /**
         * Creates tenant header security scheme for multi-tenant support.
         * 
         * @return SecurityScheme tenant header security scheme
         */
        private SecurityScheme createTenantSecurityScheme() {
                return new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-Tenant-ID")
                                .description("Tenant identifier for multi-tenant operations. Use tenant UUID or subdomain like 'democolegio'");
        }

        /**
         * Creates global security requirement.
         * 
         * @return SecurityRequirement global security requirement
         */
        private SecurityRequirement createSecurityRequirement() {
                return new SecurityRequirement()
                                .addList("bearerAuth")
                                .addList("tenantHeader");
        }
}