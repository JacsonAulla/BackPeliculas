package com.MediaWeseco.Back.config;

import lombok.RequiredArgsConstructor;

import java.util.Arrays; // <--- Import Nuevo
import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean; // <--- Import Nuevo
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered; // <--- Import Nuevo
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter; // <--- Import Nuevo

import com.MediaWeseco.Back.config.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthFilter;
        private final AuthenticationProvider authenticationProvider;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(AbstractHttpConfigurer::disable)
                                // Mantenemos esto para que Spring Security sepa que usamos CORS,
                                // aunque el filtro de abajo hará el trabajo pesado antes.
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/auth/login", "/error").permitAll()
                                                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                                                // Mantenemos el permiso explícito a OPTIONS por seguridad
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .anyRequest().authenticated())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authenticationProvider(authenticationProvider)
                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        // ------------------------------------------------------------------------
        // SOLUCIÓN NUCLEAR: Filtro CORS de Máxima Prioridad
        // Este filtro se ejecuta ANTES que Spring Security, inyectando los headers
        // necesarios para que el navegador no bloquee nada.
        // ------------------------------------------------------------------------
        @Bean
        public FilterRegistrationBean<CorsFilter> corsFilter() {
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                CorsConfiguration config = new CorsConfiguration();

                // 1. Credenciales
                config.setAllowCredentials(true);

                // 2. Origen (Frontend)
                config.setAllowedOrigins(List.of("http://localhost:5173"));

                // 3. Headers (Permitimos todo para evitar problemas con Axios)
                config.setAllowedHeaders(Arrays.asList("Origin", "Content-Type", "Accept", "Authorization",
                                "X-Requested-With", "*"));

                // 4. Métodos (Incluyendo PATCH explícitamente)
                config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));

                source.registerCorsConfiguration("/**", config);

                FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
                // ESTA LÍNEA ES LA CLAVE: Prioridad máxima
                bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
                return bean;
        }

        // Mantenemos este Bean porque securityFilterChain lo llama arriba
        // (.configurationSource(...))
        // pero funcionalmente el corsFilter() de arriba ganará la carrera.
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOrigins(List.of("http://localhost:5173"));
                configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
                configuration.setAllowedHeaders(List.of("*"));
                configuration.setAllowCredentials(true);
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}