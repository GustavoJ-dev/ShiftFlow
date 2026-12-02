package com.gestaoescalas.auth.dto;

import com.gestaoescalas.auth.enums.Role;

import java.time.LocalDateTime;

/**
 * Representa os dados de um colaborador retornados pela API.
 *
 * <p>Centraliza as informações públicas do colaborador, permitindo
 * que os dados sejam enviados nas respostas HTTP sem expor
 * informações sensíveis, como a senha armazenada.</p>
 *
 * @param id identificador único do colaborador.
 * @param name nome do colaborador.
 * @param email endereço de e-mail do colaborador.
 * @param role papel de acesso do colaborador no sistema.
 * @param active indica se o colaborador está ativo.
 * @param createdAt data e hora em que o cadastro foi criado.
 * @param updatedAt data e hora da última atualização do cadastro.
 */
public record EmployeeResponseDTO(

        Long id,
        String name,
        String email,
        Role role,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
