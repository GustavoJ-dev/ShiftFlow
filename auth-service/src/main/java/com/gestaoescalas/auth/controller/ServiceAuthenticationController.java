package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.ServiceTokenRequest;
import com.gestaoescalas.auth.service.ServiceAuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller responsável pela autenticação de clientes internos
 * e emissão de tokens JWT para comunicação entre serviços.
 *
 * <p>Disponibiliza endpoints para autenticação de clientes
 * utilizando credenciais validadas pelo serviço de autenticação.</p>
 */
@RestController
@RequestMapping("/auth-service/v1/internal")
@RequiredArgsConstructor
public class ServiceAuthenticationController {

    private final ServiceAuthenticationService serviceAuthenticationService;

    /**
     * Valida as credenciais de um cliente interno e retorna
     * um token JWT para autenticação entre serviços.
     *
     * @param request DTO contendo o identificador e segredo do cliente
     * @return resposta HTTP 200 contendo o token de acesso
     */
    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> generateToken(
            @Valid @RequestBody ServiceTokenRequest request){

        String token = serviceAuthenticationService.authenticate(
                request.clientId(),
                request.clientSecret()
        );

        return ResponseEntity.ok(Map.of("access_token", token));
    }

}
