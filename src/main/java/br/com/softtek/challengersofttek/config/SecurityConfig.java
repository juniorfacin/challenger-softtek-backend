package br.com.softtek.challengersofttek.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AnonTokenFilter anonTokenFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Proteger apenas os GET ALL de cada controller
                .requestMatchers(HttpMethod.GET, "/api/v1/sinais").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/mapeamentos").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/liderancas").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/comunicacao").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/diagnosticos-clima").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/carga-trabalho").authenticated()
                // Outras rotas já protegidas
                .requestMatchers("/api/v1/*/metrics/**").authenticated()
                .requestMatchers("/api/v1/mongo-charts/**").authenticated()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                .anyRequest().permitAll()
            )
            // Adicionar filtro JWT antes do filtro de autenticação padrão
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // Manter o filtro anônimo para as outras rotas
            .addFilterAfter(anonTokenFilter, JwtAuthenticationFilter.class)
            .build();
    }
}
