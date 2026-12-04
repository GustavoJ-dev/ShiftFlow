package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.dto.LoginRequestDTO;
import com.gestaoescalas.auth.dto.LoginResponseDTO;
import com.gestaoescalas.auth.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por autenticar colaboradores e gerar tokens JWT
 * após a validação das credenciais.
 *
 * Utiliza o {@link AuthenticationManager} para delegar o processo
 * de autenticação ao Spring Security e o {@link JwtService} para
 * gerar o token associado ao colaborador autenticado.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Autentica um colaborador utilizando suas credenciais e gera
     * um token JWT para acesso aos recursos protegidos.
     *
     * @param request DTO contendo o e-mail e a senha do colaborador
     * @return resposta contendo o token JWT, seu tipo e tempo de expiração
     * @throws IllegalStateException caso o principal autenticado
     * não corresponda ao tipo CustomUserDetails esperado
     */
    public LoginResponseDTO authenticate(LoginRequestDTO request){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(),
                        request.password())
        );

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {

            throw new IllegalStateException("Tipo de principal autenticado inesperado!");
        }

        String token = jwtService.generateToken(
                userDetails.getEmployeeId(),
                userDetails.getUsername(),
                userDetails.getRole()
        );



        return new LoginResponseDTO(
                token,
                "Bearer",
                900
        );
    }
}
