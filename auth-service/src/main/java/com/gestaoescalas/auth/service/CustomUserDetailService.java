package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por localizar colaboradores e fornecer
 * suas informações ao mecanismo de autenticação do Spring Security.
 *
 * <p>Implementa {@link UserDetailsService}, permitindo que o Spring Security
 * consulte os dados do colaborador, incluindo e-mail, senha criptografada,
 * permissões e status da conta.</p>
 *
 * <p>A classe utiliza {@link EmployeeRepository} para buscar os registros
 * persistidos no banco de dados.</p>
 */
@Service
@RequiredArgsConstructor
@NullMarked
public class CustomUserDetailService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    /**
     * Busca um colaborador pelo e-mail informado e converte seus dados
     * para o formato {@link UserDetails}, utilizado pelo Spring Security.
     *
     * <p>As informações de autenticação são obtidas da entidade Employee:
     * o e-mail é utilizado como identificador, a senha armazenada é fornecida
     * para validação pelo PasswordEncoder, o papel define as permissões
     * e o status ativo determina se a conta está habilitada.</p>
     *
     * @param email endereço de e-mail utilizado para localizar o colaborador
     * @return informações do colaborador no formato esperado pelo Spring Security
     * @throws UsernameNotFoundException caso nenhum colaborador seja encontrado
     */
    @Override
    public UserDetails loadUserByUsername(String email)  {

        Employee employee = employeeRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(()-> new UsernameNotFoundException("Colaborador não encontrado."));

        return User.builder()
                .username(employee.getEmail())
                .password(employee.getPassword())
                .roles(employee.getRole().name())
                .disabled(!employee.isActive())
                .build();
    }
}
