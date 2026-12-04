package com.gestaoescalas.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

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
     * Desabilita CSRF, estabelece sessões stateless, libera os
     * endpoints de registro e login e exige autenticação para
     * as demais requisições.
     *
     * Também configura o processamento de tokens JWT como
     * mecanismo de autenticação OAuth2 Resource Server.
     *
     * @param http objeto utilizado para configurar a segurança HTTP
     * @return cadeia de filtros de segurança configurada
     * @throws Exception caso ocorra um erro durante a configuração
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/auth-service/v1/auth/register",
                                     "/auth-service/v1/auth/login"
                    ).permitAll()
                    .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 ->
                    oauth2.jwt(Customizer.withDefaults())
            );

        return http.build();
    }
}
