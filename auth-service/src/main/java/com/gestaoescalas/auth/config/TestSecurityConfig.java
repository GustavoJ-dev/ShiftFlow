package com.gestaoescalas.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;


/**
 * Configura as regras de segurança utilizadas exclusivamente
 * durante a execução dos testes da aplicação.
 *
 * <p>Permite que as requisições realizadas no ambiente de testes
 * acessem os endpoints sem exigir autenticação, além de ajustar
 * as configurações de segurança necessárias para utilização
 * do console H2.</p>
 *
 * <p>Esta configuração é ativada somente quando o perfil
 * "test" está ativo.</p>
 *
 * @see SecurityFilterChain
 * @see HttpSecurity
 */
@Configuration
@Profile("test")
public class TestSecurityConfig {

    /**
     * Configura a cadeia de filtros de segurança para o ambiente de testes.
     *
     * <p>Desabilita a proteção CSRF, permite todas as requisições
     * sem autenticação e configura os cabeçalhos para permitir
     * que o console H2 seja exibido em frames da mesma origem.</p>
     *
     * @param http objeto utilizado pelo Spring Security para configurar
     * as regras de segurança HTTP.
     * @return cadeia de filtros de segurança configurada para os testes.
     * @throws Exception caso ocorra algum erro durante a configuração
     * da cadeia de filtros.
     */
    @Bean
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception{

        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        auth -> auth
                                .anyRequest()
                                .permitAll()
                ).headers(headers -> headers.frameOptions(
                        HeadersConfigurer.FrameOptionsConfig::sameOrigin
                ));

        return http.build();
    }
}
