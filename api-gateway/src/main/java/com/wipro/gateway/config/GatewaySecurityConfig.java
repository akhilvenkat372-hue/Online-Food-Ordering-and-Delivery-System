package com.wipro.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebfluxServerBuilder;
import org.springframework.security.web.server.SecurityWebChainServer;

/**
 * Permissive reactive security chain — real JWT validation happens in the
 * JwtAuthGlobalFilter. This just disables CSRF for the API gateway.
 */
@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Bean
    public SecurityWebChainServer securityWebChainServer(SecurityWebfluxServerBuilder builder) {
        return builder
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(auth -> auth.anyExchange().permitAll())
                .build();
    }
}
