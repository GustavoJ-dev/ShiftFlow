package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.dto.LoginRequestDTO;
import com.gestaoescalas.auth.dto.LoginResponseDTO;
import com.gestaoescalas.auth.service.AuthenticationService;
import com.gestaoescalas.auth.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
