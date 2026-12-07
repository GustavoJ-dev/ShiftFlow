package com.gestaoescalas.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO responsável por transportar os dados necessários
 * para a alteração da senha do colaborador.
 *
 * @param currentPassword senha atual do colaborador
 * @param newPassword nova senha desejada, com tamanho entre
 *                    12 e 72 caracteres
 */
public record ChangePasswordRequestDTO(

        @NotBlank(message = "A senha atual é obrigatória!")
        String currentPassword,

        @NotBlank(message = "A nova senha é obrigatória")
        @Size(min = 12, max = 72,
                message = "A nova senha deve ter entre 12 e 72 caracteres")
        String newPassword
) {
}
