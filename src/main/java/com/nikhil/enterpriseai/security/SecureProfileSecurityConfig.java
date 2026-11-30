package com.nikhil.enterpriseai.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.*;

@Configuration
@Profile("secure")
@EnableMethodSecurity
public class SecureProfileSecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").hasRole("AI_ADMIN")
                .requestMatchers("/api/knowledge/**").hasAnyRole("AI_ADMIN", "HR_ADMIN")
                .requestMatchers("/api/leave-requests/*/decision").hasAnyRole("HR_ADMIN", "MANAGER")
                .requestMatchers("/api/approvals/**").hasAnyRole("HR_ADMIN", "MANAGER")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
            .build();
    }

    @Bean
    JwtDecoder jwtDecoder() {
        String issuer = Objects.requireNonNull(System.getenv("AZURE_ISSUER_URI"),
            "AZURE_ISSUER_URI must be configured when the secure profile is active");
        String audience = Objects.requireNonNull(System.getenv("AZURE_AUDIENCE"),
            "AZURE_AUDIENCE must be configured when the secure profile is active");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withIssuerLocation(issuer).build();
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> audienceValidator = jwt ->
            jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Required audience is missing", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(withIssuer, audienceValidator));
        return decoder;
    }

    private Converter<Jwt, JwtAuthenticationToken> jwtAuthenticationConverter() {
        return jwt -> {
            Set<SimpleGrantedAuthority> authorities = new HashSet<>();
            Object rolesClaim = jwt.getClaims().get("roles"); // Entra app roles, not display-name group claims
            if (rolesClaim instanceof Collection<?> roles) {
                roles.stream().filter(String.class::isInstance).map(String.class::cast)
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .forEach(authorities::add);
            }
            String principalName = jwt.getClaimAsString("preferred_username");
            return new JwtAuthenticationToken(jwt, authorities,
                principalName == null ? jwt.getSubject() : principalName);
        };
    }
}
