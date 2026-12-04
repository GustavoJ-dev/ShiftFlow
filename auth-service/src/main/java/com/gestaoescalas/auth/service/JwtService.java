package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Serviço responsável pela geração de tokens JWT utilizados
 * na autenticação e autorização dos colaboradores.
 *
 * Utiliza um JwtEncoder para assinar os tokens e JwtProperties
 * para obter as configurações de emissor e expiração.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * Gera um token JWT contendo as informações de identificação
     * e autorização do colaborador.
     *
     * Define o emissor, subject, instante de emissão, expiração,
     * e-mail e perfil do colaborador, utilizando assinatura RS256.
     *
     * @param employeeId identificador do colaborador
     * @param email e-mail associado ao colaborador
     * @param role perfil de autorização do colaborador
     * @return token JWT assinado e serializado
     */
    public String generateToken(Long employeeId, String email, String role){

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(jwtProperties.expiration());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(employeeId.toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("email", email)
                .claim("role", role)
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
