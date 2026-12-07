package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.*;
import com.gestaoescalas.auth.service.AuthenticationService;
import com.gestaoescalas.auth.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.Lombok;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por disponibilizar os endpoints de cadastro
 * de colaboradores e autenticação do serviço.
 */
@RestController
@RequestMapping("/auth-service/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeService employeeService;
    private final AuthenticationService authenticationService;

    /**
     * Realiza o cadastro de um novo colaborador.
     *
     * @param request dados necessários para o cadastro
     * @return resposta com os dados do colaborador criado e HTTP 201
     */
    @PostMapping("/register")
    public ResponseEntity<EmployeeResponseDTO> register(
            @Valid
            @RequestBody
            EmployeeRequestDTO request){

        EmployeeResponseDTO response = employeeService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Autentica um colaborador e retorna os dados de acesso.
     *
     * @param request credenciais de autenticação
     * @return resposta contendo o token de autenticação
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid
            @RequestBody
            LoginRequestDTO request){

        LoginResponseDTO response = authenticationService.authenticate(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Realiza a troca obrigatória de senha do colaborador autenticado.
     *
     * @param request solicitação contendo a nova senha
     * @param authentication contexto de autenticação do usuário atual
     * @return resposta HTTP 204 (No Content) após a troca bem-sucedida
     */
    @PostMapping("/change-password")
    public ResponseEntity<Void> changeTemporaryPassword(
            @Valid @RequestBody ChangePasswordRequestDTO request,
            Authentication authentication){

        Jwt jwt = (Jwt) authentication.getPrincipal();

        Long employeeId = Long.valueOf(jwt.getSubject());

        authenticationService.changeTemporaryPassword(
                employeeId,
                request
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}
