package com.example.vulnerable_api.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * SecurityConfig with INTENTIONAL VULNERABILITIES for demonstration purposes.
 * 
 * VULNERABILITIES DEMONSTRATED:
 * 1. Broken Authentication - No token-based authentication, plaintext password encoding
 * 2. Broken Function Level Authorization - All endpoints accessible without role verification
 * 3. Security Misconfiguration - No HTTPS enforcement, overly permissive CORS
 * 4. No rate limiting or request throttling
 * 
 * FIXES APPLIED:
 * - Method-level security via @PreAuthorize annotations on AdminController endpoints
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtFilter jwtFilter;
    
    /**
     * VULNERABILITY: Broken Authentication
     * Uses NoOpPasswordEncoder (plaintext passwords) instead of BCrypt.
     * This is extremely dangerous - passwords are stored and compared in plaintext!
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // VULNERABILITY: No password encoding - plaintext passwords!
        // In production, this would be: return new BCryptPasswordEncoder();
        return NoOpPasswordEncoder.getInstance();
    }
    
    /**
     * Configure authentication with our custom UserDetailsService.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = 
            http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.authenticationProvider(authenticationProvider());
        return authenticationManagerBuilder.build();
    }
    
    /**
     * VULNERABILITY: Security Misconfiguration
     * The security filter chain is intentionally weak:
     * - JWT tokens have no expiration
     * - No CSRF protection
     * - No role-based access control enforcement (handled in controllers instead)
     * - No rate limiting
     * - Debug mode enabled
     */
    @Bean
    public SecurityFilterChain configureSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            // VULNERABILITY: CORS is overly permissive
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // VULNERABILITY: CSRF is disabled (risky for state-changing operations)
            .csrf(csrf -> csrf.disable())
            
            // VULNERABILITY: Session management is STATELESS (uses non-expiring JWT tokens)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Add JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            
            // VULNERABILITY: Authorization configuration without JWT expiration validation
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/debug/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated()
            );
        
        // VULNERABILITY: Debug mode enabled (if this were a property)
        http.headers(headers -> headers.frameOptions(frame -> frame.disable())); // H2 console access
        
        return http.build();
    }
    
    /**
     * VULNERABILITY: Security Misconfiguration - Overly Permissive CORS
     * Allows requests from ANY origin with credentials.
     * This enables CSRF attacks from other domains.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // VULNERABILITY: Allow all origins instead of specific whitelisted origins
        configuration.setAllowedOrigins(Arrays.asList("*"));
        
        // VULNERABILITY: Allow all HTTP methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // VULNERABILITY: Allow all headers
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // VULNERABILITY: Allow credentials over CORS
        configuration.setAllowCredentials(false); // Set to false when using * for origins
        
        // VULNERABILITY: Long max age for preflight cache
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // VULNERABILITY: Apply to all endpoints
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
