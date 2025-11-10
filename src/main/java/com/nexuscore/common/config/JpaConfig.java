package com.nexuscore.common.config;

import com.nexuscore.common.util.TenantContext;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Configuration class for JPA (Java Persistence API) settings and auditing functionality.
 * This class enables JPA repositories, auditing, and transaction management for the application.
 * 
 * Now includes multi-tenant support with schema-based isolation.
 *
 * The configuration includes:
 * - Enabling JPA repositories for multiple packages in the nexuscore system
 * - Setting up JPA auditing with a custom auditor provider
 * - Enabling transaction management
 * - Multi-tenant configuration with schema switching
 *
 * The class provides:
 * 1. An AuditorAware bean that integrates with Spring Security for entity auditing
 * 2. A custom SpringSecurityAuditorAware implementation that determines the current auditor
 * 3. Multi-tenant configuration for schema-based isolation
 *
 * @see org.springframework.data.jpa.repository.config.EnableJpaRepositories
 * @see org.springframework.data.jpa.repository.config.EnableJpaAuditing
 * @see org.springframework.transaction.annotation.EnableTransactionManagement
 */
@Configuration
@EnableJpaRepositories(basePackages = {
    "com.nexuscore.auth.repository",
    "com.nexuscore.common.repository",
    "com.nexuscore.admission.repository",
    "com.nexuscore.academic.repository",
    "com.nexuscore.routes.repository",
    "com.nexuscore.assets.repository",
    "com.nexuscore.access.repository",
    "com.nexuscore.combo_card.repository",
    "com.nexuscore.logistics.repository",
    "com.nexuscore.schedules.repository",
    "com.nexuscore.payment.repository",
    "com.nexuscore.publiccontent.repository"
})
@EntityScan(basePackages = {
        "com.nexuscore.auth.repository",
        "com.nexuscore.common.repository",
        "com.nexuscore.admission.repository",
        "com.nexuscore.academic.repository",
        "com.nexuscore.routes.repository",
        "com.nexuscore.assets.repository",
        "com.nexuscore.access.repository",
        "com.nexuscore.combo_card.repository",
        "com.nexuscore.logistics.repository",
        "com.nexuscore.schedules.repository",
        "com.nexuscore.payment.repository",
        "com.nexuscore.publiccontent.repository"
})
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableTransactionManagement
public class JpaConfig {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Creates and configures an AuditorAware bean that provides the current auditor for JPA auditing.
     * This implementation uses Spring Security to automatically track who creates/modifies entities.
     *
     * @return A SpringSecurityAuditorAware instance that implements AuditorAware<String>
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new SpringSecurityAuditorAware();
    }

    /**
     * Multi-tenant connection provider for schema-based isolation
     */
    @Bean
    public MultiTenantConnectionProvider multiTenantConnectionProvider(DataSource dataSource) {
        return new SchemaBasedMultiTenantConnectionProvider(dataSource);
    }

    /**
     * Tenant identifier resolver for determining current tenant schema
     */
    @Bean
    public CurrentTenantIdentifierResolver currentTenantIdentifierResolver() {
        return new SchemaBasedTenantIdentifierResolver();
    }

    /**
     * Custom entity manager factory with multi-tenant support
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource,
            MultiTenantConnectionProvider multiTenantConnectionProvider,
            CurrentTenantIdentifierResolver currentTenantIdentifierResolver) {
        
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.nexuscore");
        
        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.multiTenancy", "SCHEMA");
        properties.put("hibernate.tenant_identifier_resolver", currentTenantIdentifierResolver);
        properties.put("hibernate.multi_tenant_connection_provider", multiTenantConnectionProvider);
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.show_sql", "false");
        properties.put("hibernate.format_sql", "true");
        properties.put("hibernate.use_sql_comments", "true");
        
        em.setJpaPropertyMap(properties);
        
        return em;
    }

    /**
     * Implementation of AuditorAware interface to provide auditor information for JPA entity auditing.
     * This class is responsible for determining the current user/auditor for audit purposes in the system.
     * 
     * The auditor is determined based on the Spring Security authentication context:
     * - If there is no authentication
     * - If the user is not authenticated
     * - If the principal is "anonymousUser"
     * Then "system" is returned as the auditor.
     * Otherwise, returns the authenticated user's name.
     * 
     * @see org.springframework.data.domain.AuditorAware
     * @see org.springframework.security.core.Authentication
     * @see org.springframework.security.core.context.SecurityContextHolder
     */
    public static class SpringSecurityAuditorAware implements AuditorAware<String> {
        
        @Override
        public Optional<String> getCurrentAuditor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || 
                !authentication.isAuthenticated() || 
                "anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.of("system");
            }
            
            return Optional.of(authentication.getName());
        }
    }

    /**
     * Schema-based multi-tenant connection provider
     * Handles the physical database connections for different tenant schemas
     */
    public static class SchemaBasedMultiTenantConnectionProvider implements MultiTenantConnectionProvider {
        
        private final DataSource dataSource;
        
        public SchemaBasedMultiTenantConnectionProvider(DataSource dataSource) {
            this.dataSource = dataSource;
        }
        
        @Override
        public java.sql.Connection getAnyConnection() throws java.sql.SQLException {
            return dataSource.getConnection();
        }
        
        @Override
        public void releaseAnyConnection(java.sql.Connection connection) throws java.sql.SQLException {
            connection.close();
        }
        
        @Override
        public java.sql.Connection getConnection(String tenantIdentifier) throws java.sql.SQLException {
            java.sql.Connection connection = dataSource.getConnection();
            connection.createStatement().execute("SET search_path TO " + tenantIdentifier + ", public");
            return connection;
        }
        
        @Override
        public void releaseConnection(String tenantIdentifier, java.sql.Connection connection) throws java.sql.SQLException {
            connection.close();
        }
        
        @Override
        public boolean supportsAggressiveRelease() {
            return false;
        }
        
        @Override
        public boolean isUnwrappableAs(Class<?> unwrapType) {
            return false;
        }
        
        @Override
        public <T> T unwrap(Class<T> unwrapType) {
            throw new UnsupportedOperationException("Can't unwrap this");
        }
    }

    /**
     * Schema-based tenant identifier resolver
     * Determines the current tenant schema based on TenantContext
     */
    public static class SchemaBasedTenantIdentifierResolver implements CurrentTenantIdentifierResolver {
        
        @Override
        public String resolveCurrentTenantIdentifier() {
            String schemaName = TenantContext.getSchemaName();
            if (schemaName == null || schemaName.trim().isEmpty()) {
                return "public";
            }
            return schemaName;
        }
        
        @Override
        public boolean validateExistingCurrentSessions() {
            return true;
        }
    }
}