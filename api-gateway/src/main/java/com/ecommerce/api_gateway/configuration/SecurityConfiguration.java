package com.ecommerce.api_gateway.configuration;

import com.ecommerce.api_gateway.enums.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {

    private static final String PRODUCT_PATH = "/api/v1/product/**";
    private static final String INVENTORY_PATH = "/api/v1/inventory/**";
    private static final String ORDER_PATH = "/api/v1/order/**";

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity serverHttpSecurity) {
        serverHttpSecurity.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/eureka/**").permitAll()
                        /* GET */
                        .pathMatchers(HttpMethod.GET, PRODUCT_PATH).permitAll()
                        .pathMatchers(HttpMethod.GET, INVENTORY_PATH).permitAll()
                        .pathMatchers(HttpMethod.GET, ORDER_PATH).hasAnyRole(Role.ADMIN.name(), Role.USER.name())
                        /* POST */
                        .pathMatchers(HttpMethod.POST, "/api/v1/order").hasRole(Role.USER.name())
                        /* OTHERS */
                        .pathMatchers(PRODUCT_PATH).hasRole(Role.ADMIN.name())
                        .pathMatchers(INVENTORY_PATH).hasRole(Role.ADMIN.name())
                        .pathMatchers(ORDER_PATH).hasRole(Role.ADMIN.name())
                        .anyExchange().authenticated())

                .oauth2ResourceServer(oauth2 -> oauth2.jwt(spec -> spec
                        .jwtAuthenticationConverter(reactiveJwtAuthenticationConverter())));

        return serverHttpSecurity.build();
    }

    @SuppressWarnings("unchecked")
    private ReactiveJwtAuthenticationConverterAdapter reactiveJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccessMap = (Map<String, Object>) jwt.getClaims().get("realm_access");
            if (realmAccessMap == null) return Collections.emptyList();

            Collection<String> roles = (Collection<String>) realmAccessMap.get("roles");

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toSet());
        });

        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}
