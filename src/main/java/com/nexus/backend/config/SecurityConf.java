package com.nexus.backend.config;

import java.io.IOException;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConf {

    private static final String ROTAS_COLABORADORES = "/colaboradores/**";

    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.PUT, "/pedidos/*/desconto").hasRole("GERENTE")
                .requestMatchers(HttpMethod.PUT, "/pedidos/*/credito").hasRole("FINANCEIRO")
                .requestMatchers(HttpMethod.POST, ROTAS_COLABORADORES).hasRole("GERENTE")
                .requestMatchers(HttpMethod.PUT, ROTAS_COLABORADORES).hasRole("GERENTE")
                .requestMatchers(HttpMethod.DELETE, ROTAS_COLABORADORES).hasRole("GERENTE")
                .anyRequest().permitAll()
            )
            .httpBasic(basic -> basic.authenticationEntryPoint((request, response, exception) -> escreverErro(response,
                HttpStatus.UNAUTHORIZED, "Informe username e password de um colaborador")))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, exception) -> escreverErro(response,
                    HttpStatus.UNAUTHORIZED, "Informe username e password de um colaborador"))
                .accessDeniedHandler((request, response, exception) -> escreverErro(response,
                    HttpStatus.FORBIDDEN, "O colaborador autenticado nao possui permissao para esta operacao"))
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(List.of("http://localhost:5173"));
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("*"));
        configuracao.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracao);

        return source;
    }

    private void escreverErro(HttpServletResponse response, HttpStatus status, String detalhe) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setDetail(detalhe);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(problem));
    }
}
