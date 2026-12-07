package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.dto.ChangePasswordRequestDTO;
import com.gestaoescalas.auth.dto.LoginRequestDTO;
import com.gestaoescalas.auth.dto.LoginResponseDTO;
import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável pela autenticação de colaboradores,
 * geração de tokens JWT e gerenciamento da troca obrigatória
 * de senha.
 *
 * <p>Utiliza o {@link AuthenticationManager} para delegar o processo
 * de autenticação ao Spring Security e o {@link JwtService} para
 * gerar tokens associados aos colaboradores autenticados.</p>
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Autentica um colaborador utilizando suas credenciais e gera
     * um token JWT para acesso aos recursos protegidos.
     *
     * @param request DTO contendo o email e a senha do colaborador
     * @return resposta contendo o token JWT, seu tipo,
     *         tempo de expiração e indicação de troca obrigatória de senha
     * @throws IllegalStateException caso o principal autenticado
     *                               não corresponda ao tipo esperado
     */
    public LoginResponseDTO authenticate(LoginRequestDTO request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException(
                    "Tipo de principal autenticado inesperado!"
            );
        }

        String token = jwtService.generateToken(
                userDetails.getEmployeeId(),
                userDetails.getUsername(),
                userDetails.getRole(),
                userDetails.isMustChangePassword()
        );

        return new LoginResponseDTO(
                token,
                "Bearer",
                900,
                userDetails.isMustChangePassword()
        );
    }

    /**
     * Realiza a troca obrigatória de senha de um colaborador.
     *
     * <p>Verifica a existência do colaborador, a obrigatoriedade
     * da alteração, a validade da senha atual e se a nova senha
     * é diferente da senha anterior.</p>
     *
     * <p>Após as validações, atualiza a senha utilizando o
     * codificador configurado e desativa a exigência de troca.</p>
     *
     * @param employeeId identificador do colaborador
     * @param request DTO contendo a senha atual e a nova senha
     * @throws UsernameNotFoundException caso o colaborador não exista
     * @throws IllegalStateException caso não exista troca obrigatória pendente
     * @throws BadCredentialsException caso a senha atual seja inválida
     * @throws IllegalArgumentException caso a nova senha seja igual à atual
     */
    @Transactional
    public void changeTemporaryPassword(Long employeeId, ChangePasswordRequestDTO request) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Colaborador não encontrado!")
                );

        if (!employee.isMustChangePassword()) {

            throw new IllegalStateException("A troca obrigatória de senha não está pendente.");
        }

        if (!passwordEncoder.matches(
                request.currentPassword(),
                employee.getPassword())) {

            throw new BadCredentialsException("Senha atual inválida.");
        }

        if (request.currentPassword().equals(request.newPassword())) {

            throw new IllegalArgumentException("A nova senha deve ser diferente da atual.");
        }

        employee.completePasswordChange(
                passwordEncoder.encode(request.newPassword())
        );
    }
}