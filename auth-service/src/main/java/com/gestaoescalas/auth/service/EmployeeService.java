package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.EmailAlreadyExistsException;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Service responsável por gerenciar os colaboradores
 * e aplicar suas regras relacionadas.
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Verifica se um colaborador existe e está ativo no sistema.
     *
     * @param employeeId identificador do colaborador.
     * @return true se o colaborador existir e estiver ativo.
     */

    public boolean isEmployeeActive(Long employeeId){

        return employeeRepository.existsByIdAndActiveTrue(employeeId);
    }

    public EmployeeResponseDTO register(EmployeeRequestDTO request){

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (employeeRepository.existsByEmailIgnoreCase(email)){

            throw new EmailAlreadyExistsException(email);
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        Employee employee = new Employee(

                request.name().trim(),
                email,
                encodedPassword,
                Role.EMPLOYEE,
                true
        );

        Employee savedEmployee = employeeRepository.save(employee);

        return new EmployeeResponseDTO(
                savedEmployee.getId(),
                savedEmployee.getName(),
                savedEmployee.getEmail(),
                savedEmployee.getRole(),
                savedEmployee.isActive(),
                savedEmployee.getCreatedAt(),
                savedEmployee.getUpdatedAt()
        );
    }
}
