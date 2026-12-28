package com.eventhubindia.common.config;

import com.eventhubindia.common.security.JwtAuthFilter;
import com.eventhubindia.common.security.RateLimitFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // enables @PreAuthorize("hasRole('ADMIN')") etc. on controller methods
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimitFilter rateLimitFilter;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/**",
            "/api/v1/catalog/**",
            "/api/v1/vendors/search",
            "/api/v1/vendors/compare",
            "/api/v1/cms/**",
            "/api/v1/payments/webhook",
            "/swagger-ui/**",
            "/api-docs/**",
            "/actuator/health",
            "/ws/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // stateless JWT API — CSRF protection is for cookie-based sessions
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                    // Public browsing of vendor profiles/catalog/media/availability (marketplace pages
                    // anyone can view, logged in or not). Order matters: this must come before the
                    // /me/** rule below since /me/** would otherwise be excluded by this broader match
                    // anyway (Spring evaluates rules in order, and "me" never matches the {id}/{vendorId}
                    // path variable patterns here), but we keep /me/** explicit and first for clarity.
                    .requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/api/v1/super-admin/**").hasRole("SUPER_ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/v1/payments/*/refund").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/api/v1/vendors/me/**").hasRole("VENDOR")
                    .requestMatchers("/api/v1/bookings/vendor").hasRole("VENDOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/accept").hasRole("VENDOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/reject").hasRole("VENDOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/confirm").hasRole("VENDOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/complete").hasRole("VENDOR")
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/{id}").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/*/services").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/*/listings").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/*/packages").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/*/media").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/vendors/*/availability").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/reviews/vendor/*").permitAll()
                    .anyRequest().authenticated()
            )
            // RateLimitFilter first: reject abusive traffic on login/OTP/register/
            // refresh/webhook before spending any effort on JWT parsing or auth.
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthFilter, RateLimitFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
