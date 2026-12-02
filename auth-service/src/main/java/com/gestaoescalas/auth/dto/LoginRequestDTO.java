package com.gestaoescalas.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Representa os dados recebidos na requisição de autenticação de um colaborador.
 *
 * <p>Define as credenciais necessárias para realizar o login na aplicação,
 * incluindo validações para garantir que o e-mail e a senha sejam informados.</p>
 *
 * @param email endereço de e-mail utilizado para identificar o colaborador.
 * @param password senha informada pelo colaborador durante o login.
 */
public record LoginRequestDTO(

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        String password
) {
}
