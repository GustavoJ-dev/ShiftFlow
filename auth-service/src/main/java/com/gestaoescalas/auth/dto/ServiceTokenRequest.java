package com.gestaoescalas.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Representa a requisição de autenticação de um cliente de serviço
 * para obtenção de um token JWT utilizado na comunicação
 * entre microsserviços.
 *
 * <p>Contém o identificador e o segredo do cliente,
 * ambos obrigatórios para autenticação.</p>
 *
 * @param clientId identificador do cliente de serviço
 * @param clientSecret segredo utilizado para autenticar o cliente
 */
public record ServiceTokenRequest(

        @NotBlank
        String clientId,

        @NotBlank
        String clientSecret
) {
}
