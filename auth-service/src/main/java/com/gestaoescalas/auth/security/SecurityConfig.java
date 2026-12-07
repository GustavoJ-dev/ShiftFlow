package com.gestaoescalas.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

/**
 * Configura as políticas de segurança HTTP da aplicação,
 * definindo regras de autorização, gerenciamento de sessões
 * e autenticação baseada em JWT.
 */
@Configuration
public class SecurityConfig {

    /**
     * Define e configura a cadeia de filtros de segurança HTTP.
     *
     * <p>Desabilita CSRF, estabelece sessões stateless, libera os
     * endpoints de registro e login e exige autenticação para
     * as demais requisições.</p>
     *
     * <p>Também configura o processamento de tokens JWT como
     * mecanismo de autenticação OAuth2 Resource Server.</p>
     *
     * @param http objeto utilizado para configurar a segurança HTTP
     * @return cadeia de filtros de segurança configurada
     * @throws Exception caso ocorra um erro durante a configuração
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth-service/v1/auth/register",
                                "/auth-service/v1/auth/login"
                        ).permitAll()
                        .requestMatchers(
                                "/auth-service/v1/auth/change-password"
                        ).hasAuthority("ROLE_PASSWORD_CHANGE_REQUIRED")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    /**
     * Configura a conversão das informações presentes no JWT
     * em autoridades reconhecidas pelo Spring Security.
     *
     * <p>Quando o token indica que o colaborador precisa alterar
     * sua senha, concede exclusivamente a autoridade de troca
     * obrigatória. Caso contrário, atribui a autoridade baseada
     * no papel informado no token.</p>
     *
     * @return conversor responsável por extrair as autoridades
     *         de autorização do JWT
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            Boolean mustChange = jwt.getClaim("must_change_password");

            if (Boolean.TRUE.equals(mustChange)) {

                return List.of(new SimpleGrantedAuthority("ROLE_PASSWORD_CHANGE_REQUIRED"));
            }

            String role = jwt.getClaimAsString("role");

            return List.of(new SimpleGrantedAuthority("ROLE_" + role));
        });

        return converter;
    }
}