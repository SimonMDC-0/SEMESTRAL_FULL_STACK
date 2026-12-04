package com.thy.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Rutas publicas base
                        .requestMatchers("/api/auth/**", "/error").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        // Territorios: lectura publica, escritura solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/territorios/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/territorios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/territorios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/territorios/**").hasRole("ADMIN")

                        // Blog: lectura publica, escritura solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/blog/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/blog/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/blog/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/blog/**").hasRole("ADMIN")

                        // Contacto: envio publico, lectura y borrado solo ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/contacto/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/contacto/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/contacto/**").hasRole("ADMIN")

                        // Transacciones: solicitud de compra publica, gestion completa solo ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/transacciones/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/transacciones/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/transacciones/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/transacciones/**").hasRole("ADMIN")

                        // Rutas de metricas admin
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Cualquier otra ruta exige un token JWT valido
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
