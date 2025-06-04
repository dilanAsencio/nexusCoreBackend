package com.nexuscore.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.Optional;


/**
 * Configuration class for JPA (Java Persistence API) settings and auditing functionality.
 * This class enables JPA repositories, auditing, and transaction management for the application.
 *
 * The configuration includes:
 * - Enabling JPA repositories for multiple packages in the nexuscore system
 * - Setting up JPA auditing with a custom auditor provider
 * - Enabling transaction management
 *
 * The class provides two main components:
 * 1. An AuditorAware bean that integrates with Spring Security for entity auditing
 * 2. A custom SpringSecurityAuditorAware implementation that determines the current auditor
 *
 * @see org.springframework.data.jpa.repository.config.EnableJpaRepositories
 * @see org.springframework.data.jpa.repository.config.EnableJpaAuditing
 * @see org.springframework.transaction.annotation.EnableTransactionManagement
 */
@Configuration
@EnableJpaRepositories(basePackages = {
    "com.nexuscore.auth.repository",
    "com.nexuscore.common.repository",
    "com.nexuscore.admissions.repository",
    "com.nexuscore.academic.repository",
    "com.nexuscore.routes.repository",
    "com.nexuscore.assets.repository",
    "com.nexuscore.access.repository",
    "com.nexuscore.combo_card.repository",
    "com.nexuscore.logistics.repository",
    "com.nexuscore.schedules.repository"
})
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableTransactionManagement
public class JpaConfig {

    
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
}