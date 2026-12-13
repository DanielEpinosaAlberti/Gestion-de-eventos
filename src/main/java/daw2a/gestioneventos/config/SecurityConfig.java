package daw2a.gestioneventos.config;

import daw2a.gestioneventos.dto.ApiError;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtService jwtService,
                                                   UserDetailsService userDetailsService,
                                                   RevokedTokenService revokedTokenService,
                                                   ObjectMapper objectMapper,
                                                   @Value("${spring.h2.console.enabled:false}") boolean h2ConsoleEnabled) throws Exception {
        // Instancia local (no @Bean) para que Boot no la registre además como filtro de servlet,
        // lo que haría que OncePerRequestFilter la ejecutara una sola vez fuera de la cadena de seguridad.
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService, userDetailsService, revokedTokenService, objectMapper);
        http
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                auth.requestMatchers("/auth/login", "/auth/register").permitAll();
                if (h2ConsoleEnabled) {
                    auth.requestMatchers("/h2-console/**").permitAll();
                }
                auth.requestMatchers(HttpMethod.POST, "/api/v1/eventos/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.PUT, "/api/v1/eventos/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.DELETE, "/api/v1/eventos/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.POST, "/api/v1/organizadores/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.PUT, "/api/v1/organizadores/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.DELETE, "/api/v1/organizadores/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.POST, "/api/v1/participantes/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.PUT, "/api/v1/participantes/**").hasRole("ORGANIZADOR");
                auth.requestMatchers(HttpMethod.DELETE, "/api/v1/participantes/**").hasRole("ORGANIZADOR");
                auth.requestMatchers("/api/v1/**").authenticated();
                auth.anyRequest().authenticated();
            })
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, ex) -> escribirError(response, request.getRequestURI(), objectMapper, HttpStatus.UNAUTHORIZED, "No autenticado"))
                .accessDeniedHandler((request, response, ex) -> escribirError(response, request.getRequestURI(), objectMapper, HttpStatus.FORBIDDEN, "Acceso denegado"))
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private static void escribirError(jakarta.servlet.http.HttpServletResponse response,
                                      String path,
                                      ObjectMapper objectMapper,
                                      HttpStatus status,
                                      String mensaje) throws java.io.IOException {
        ApiError error = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(mensaje)
                .path(path)
                .build();
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), error);
    }
}
