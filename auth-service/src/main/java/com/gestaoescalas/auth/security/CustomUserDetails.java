package com.gestaoescalas.auth.security;

import com.gestaoescalas.auth.entity.Employee;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Representa os detalhes de autenticação e autorização de um colaborador
 * no contexto do Spring Security.
 *
 * Implementa {@link UserDetails} para fornecer as informações necessárias
 * à autenticação, controle de permissões e verificação do estado da conta.
 */
@NullMarked
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long employeeId;
    private final String email;
    private final String password;
    private final String role;
    private final boolean active;

    /**
     * Cria os detalhes de segurança a partir de uma entidade colaborador.
     *
     * @param employee entidade contendo os dados do colaborador
     */
    public CustomUserDetails(Employee employee) {
        this.employeeId = employee.getId();
        this.email = employee.getEmail();
        this.password = employee.getPassword();
        this.role = employee.getRole().name();
        this.active = employee.isActive();
    }

    /**
     * Retorna as permissões associadas ao perfil do colaborador.
     *
     * @return coleção de autoridades reconhecidas pelo Spring Security
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    /**
     * Retorna o e-mail utilizado como identificador de autenticação.
     *
     * @return e-mail do colaborador
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Verifica se a conta do colaborador está habilitada.
     *
     * @return true se o colaborador estiver ativo, false caso contrário
     */
    @Override
    public boolean isEnabled() {
        return active;
    }
}
