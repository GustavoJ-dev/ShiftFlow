package com.gestaoescalas.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseDTOTest {

    @Test
    void shouldCreateLoginResponse() {

        LoginResponseDTO dto = new LoginResponseDTO(
                "jwt-access-token",
                "Bearer",
                3600,
                false
        );

        assertEquals("jwt-access-token", dto.accessToken());
        assertEquals("Bearer", dto.tokenType());
        assertEquals(3600, dto.expiresIn());
        assertFalse(dto.mustChangePassword());
    }

    @Test
    void shouldIndicateMandatoryPasswordChange() {

        LoginResponseDTO dto = new LoginResponseDTO(
                "jwt-access-token",
                "Bearer",
                3600,
                true
        );

        assertTrue(dto.mustChangePassword());
    }
}
