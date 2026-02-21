package com.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
                return authConfig.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                // Public endpoints
                                                .requestMatchers("/", "/css/**", "/js/**", "/images/**", "/webjars/**",
                                                                "/bootstrap/**", "/bootstrap-5.3.3-dist/**")
                                                .permitAll()
                                                .requestMatchers("/error", "/error/**").permitAll()
                                                .requestMatchers("/api/auth/**").permitAll()
                                                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**",
                                                                "/swagger-ui.html")
                                                .permitAll()

                                                // Admin only endpoints
                                                .requestMatchers("/admin/importar").hasRole("ADMIN")
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/api/users/**").hasRole("ADMIN")

                                                // Authenticated endpoints (any logged-in user, including ADMIN)
                                                .requestMatchers("/test/**", "/tests/**", "/puntuacion/**")
                                                .authenticated()
                                                .requestMatchers("/api/preguntas/**", "/api/tests/**", "/api/temas/**")
                                                .authenticated()

                                                // Default: allow all other requests (public access)
                                                .anyRequest().permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/api/auth/logout")
                                                .logoutSuccessUrl("/")
                                                .invalidateHttpSession(true)
                                                .deleteCookies("JSESSIONID")
                                                .permitAll())
                                .exceptionHandling(exception -> exception
                                                .accessDeniedPage("/error/403")
                                                .authenticationEntryPoint((request, response, authException) -> {
                                                        String requestUri = request.getRequestURI();
                                                        String accept = request.getHeader("Accept");
                                                        boolean isApi = requestUri.startsWith("/api/")
                                                                        || (accept != null && accept
                                                                                        .contains("application/json"));
                                                        if (isApi) {
                                                                response.setStatus(401);
                                                                response.setContentType("application/json");
                                                                response.getWriter().write(
                                                                                "{\"authenticated\":false,\"message\":\"Debe iniciar sesión\"}");
                                                        } else {
                                                                // For Thymeleaf pages, redirect to React login
                                                                response.sendRedirect("http://localhost:8080/login");
                                                        }
                                                }))
                                .csrf(csrf -> csrf
                                                .ignoringRequestMatchers("/api/**") // Disable CSRF for API endpoints
                                )
                                .cors(cors -> cors.configure(http)); // Enable CORS for React

                return http.build();
        }

        @Bean
        public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
                org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
                configuration.setAllowedOrigins(
                                java.util.Arrays.asList("http://localhost:8080")); // React frontend
                configuration.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(java.util.Arrays.asList("*"));
                configuration.setAllowCredentials(true);
                org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}
