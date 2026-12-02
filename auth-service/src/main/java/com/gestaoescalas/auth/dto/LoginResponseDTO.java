package com.gestaoescalas.auth.dto;

public record LoginResponseDTO (

        String accessToken,
        String tokenType,
        long expiresIn
){
}
