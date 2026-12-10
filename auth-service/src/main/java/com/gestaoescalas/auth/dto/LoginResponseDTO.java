package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO responsável por representar a resposta retornada
 * após uma autenticação bem-sucedida.
 *
 * @param accessToken token de acesso JWT emitido para o usuário
 * @param tokenType tipo do token de autenticação
 * @param expiresIn tempo de expiração do token em segundos
 * @param mustChangePassword indica se o usuário deve realizar
 *                           a troca obrigatória de senha
 */
@Schema(description = "Resposta retornada após autenticação do usuário.")
public record LoginResponseDTO (

        @Schema(description = "Token JWT utilizado para autenticação nas requisições.",
                example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Tipo de token utilizado na autenticação.",
                example = "Bearer")
        String tokenType,

        @Schema(description = "Tempo de validade do token em segundos.",
                example = "3600")
        long expiresIn,

        @Schema(description = "Indica se o colaborador precisa alterar a senha temporária.",
                example = "true")
        boolean mustChangePassword
){
}
