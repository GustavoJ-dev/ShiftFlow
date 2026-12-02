package com.gestaoescalas.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


/**
 * Representa os dados recebidos na requisição de cadastro de um colaborador.
 *
 * <p>Define os campos necessários para o cadastro e suas respectivas
 * validações, garantindo que as informações recebidas atendam aos
 * critérios estabelecidos pela aplicação.</p>
 *
 * @param name nome do colaborador, obrigatório e limitado a 150 caracteres.
 * @param email e-mail do colaborador, obrigatório, válido e limitado a 150 caracteres.
 * @param password senha do colaborador, obrigatória e com no mínimo 8 caracteres.
 */

public record EmployeeRequestDTO(

        @NotBlank(message = "O nome é obrigatório!")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String name,

        @NotBlank(message = "O e-mail é obrigatório!")
        @Email(message = "Informe um e-mail válido!")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.")
        String password
) {
}
