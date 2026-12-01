package com.gestaoescalas.auth.dto;

import com.gestaoescalas.auth.enums.Role;

import java.time.LocalDateTime;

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
