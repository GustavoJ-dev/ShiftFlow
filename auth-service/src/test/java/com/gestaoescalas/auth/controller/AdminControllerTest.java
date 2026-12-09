package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private AdminController adminController;

    @Test
    void shouldRegisterAdminSuccessfully() {

        EmployeeRequestDTO request =
                new EmployeeRequestDTO("Admin", "admin@email.com", "password");

        EmployeeResponseDTO expectedResponse =
                new EmployeeResponseDTO(
                        1L,
                        "Admin",
                        "admin@email.com",
                        Role.ADMIN,
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now()
                );

        when(employeeService.registerAdmin(request))
                .thenReturn(expectedResponse);

        ResponseEntity<EmployeeResponseDTO> response =
                adminController.registerAdmin(request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(employeeService).registerAdmin(request);
    }
}