package com.gestaoescalas.auth.dto;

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

public record LoginResponseDTO (

        String accessToken,
        String tokenType,
        long expiresIn,
        boolean mustChangePassword
){
}
