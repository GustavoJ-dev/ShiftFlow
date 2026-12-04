
package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailService customUserDetailService;

    @Test
    void shouldLoadUserByUsernameWhenEmployeeExists() {

        Employee employee = mock(Employee.class);

        when(employee.getRole()).thenReturn(Role.EMPLOYEE);
        when(employee.isActive()).thenReturn(true);

        when(employeeRepository.findByEmailIgnoreCase("gustavo@email.com"))
                .thenReturn(Optional.of(employee));

        UserDetails result =
                customUserDetailService.loadUserByUsername("gustavo@email.com");

        assertNotNull(result);
        assertInstanceOf(CustomUserDetails.class, result);

        verify(employeeRepository).findByEmailIgnoreCase("gustavo@email.com");
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotExist() {

        when(employeeRepository.findByEmailIgnoreCase("inexistente@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailService.loadUserByUsername("inexistente@email.com")
        );

        verify(employeeRepository).findByEmailIgnoreCase("inexistente@email.com");
    }
}