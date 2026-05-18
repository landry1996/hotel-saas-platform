package com.toltect.hotelplatform.technical.security;

import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import com.toltect.hotelplatform.technical.multitenancy.resolver.CompositeTenantResolver;
import com.toltect.hotelplatform.technical.multitenancy.resolver.DomainTenantResolver;
import com.toltect.hotelplatform.technical.multitenancy.resolver.HeaderTenantResolver;
import com.toltect.hotelplatform.technical.multitenancy.resolver.JwtTenantResolver;
import com.toltect.hotelplatform.technical.multitenancy.resolver.TenantResolver;
import com.toltect.hotelplatform.technical.multitenancy.service.TenantDirectoryService;
import com.toltect.hotelplatform.technical.security.jwt.JwtAuthenticationFilter;
import com.toltect.hotelplatform.technical.security.jwt.JwtProperties;
import com.toltect.hotelplatform.technical.security.jwt.JwtTokenService;
import com.toltect.hotelplatform.technical.web.TenantResolutionFilter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({MultiTenantProperties.class, JwtProperties.class})
public class SecurityConfiguration {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:4200",
                "http://localhost:4201",
                "http://127.0.0.1:4200"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public TenantResolver tenantResolver(TenantDirectoryService tenantDirectoryService,
                                         MultiTenantProperties properties,
                                         JwtTokenService jwtTokenService) {
        return new CompositeTenantResolver(List.of(
                new DomainTenantResolver(tenantDirectoryService, properties),
                new HeaderTenantResolver(tenantDirectoryService, properties),
                new JwtTenantResolver(jwtTokenService, tenantDirectoryService, properties)
        ));
    }

    @Bean
    public TenantResolutionFilter tenantResolutionFilter(TenantResolver tenantResolver,
                                                         MultiTenantProperties properties) {
        return new TenantResolutionFilter(tenantResolver, properties);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        return new JwtAuthenticationFilter(jwtTokenService);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   TenantResolutionFilter tenantResolutionFilter,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. Public paths — no authentication required
                        .requestMatchers(
                                "/actuator/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api/platform/auth/**",
                                "/api/platform/provisioning/**"
                        ).permitAll()
                        // 2. Platform admin paths — platform roles only
                        //    Sub-path restrictions (billing, security, support-access)
                        //    are enforced by @PreAuthorize on each method.
                        .requestMatchers("/api/platform/admin/**")
                            .hasAnyRole("PLATFORM_SUPER_ADMIN", "PLATFORM_SUPPORT",
                                        "PLATFORM_BILLING_ADMIN", "PLATFORM_SECURITY_AUDITOR")
                        // 3. All remaining API paths — explicitly deny platform-level roles.
                        //    Platform admins must use /api/platform/admin/** exclusively;
                        //    they must never reach tenant domain endpoints directly.
                        .requestMatchers("/api/**").access((authSupplier, ctx) -> {
                            var principal = authSupplier.get();
                            boolean isPlatformRole = principal.getAuthorities().stream()
                                    .map(g -> g.getAuthority())
                                    .anyMatch(r -> r.startsWith("ROLE_PLATFORM_"));
                            return new AuthorizationDecision(principal.isAuthenticated() && !isPlatformRole);
                        })
                        .anyRequest().authenticated())
                .addFilterBefore(tenantResolutionFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthenticationFilter, TenantResolutionFilter.class);
        return http.build();
    }
}
