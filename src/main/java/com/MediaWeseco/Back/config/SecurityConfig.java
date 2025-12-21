package com.MediaWeseco.Back.config;

import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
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
import org.springframework.web.filter.CorsFilter;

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
                                // Mantenemos esto para que Spring Security sepa que usamos CORS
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
        // Este filtro se ejecuta ANTES que Spring Security.
        // ------------------------------------------------------------------------
        @Bean
        public FilterRegistrationBean<CorsFilter> corsFilter() {
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                CorsConfiguration config = new CorsConfiguration();

                // 1. Credenciales
                config.setAllowCredentials(true);

                // 2. Origen (Frontend) - ¡AQUÍ ESTÁ EL CAMBIO CLAVE!
                config.setAllowedOrigins(Arrays.asList(
                                "http://localhost:5173", // Para desarrollo local
                                "https://front-peliculas.vercel.app" // Para producción en Vercel
                ));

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

        // Bean para configuración estándar de Spring Security
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();

                // ¡AQUÍ TAMBIÉN AGREGAMOS VERCEL!
                configuration.setAllowedOrigins(Arrays.asList(
                                "http://localhost:5173",
                                "https://front-peliculas.vercel.app"));

                configuration.setAllowedMethods(
                                Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
                configuration.setAllowedHeaders(List.of("*"));
                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}