package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.config.ServiceClientProperties;
import com.gestaoescalas.auth.dto.*;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.security.SecurityConfig;
import com.gestaoescalas.auth.service.AuthenticationService;
import com.gestaoescalas.auth.service.EmployeeService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private ServiceClientProperties serviceClientProperties;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRegisterEmployeeSuccessfully() throws Exception {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "senha123"
        );

        EmployeeResponseDTO response = new EmployeeResponseDTO(
                1L,
                "Gustavo Silva",
                "gustavo@email.com",
                Role.EMPLOYEE,
                true,
                null,
                null
        );

        when(employeeService.register(any(EmployeeRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth-service/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Gustavo Silva"))
                .andExpect(jsonPath("$.email").value("gustavo@email.com"));

        verify(employeeService).register(any(EmployeeRequestDTO.class));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "senha123"
        );

        LoginResponseDTO response = new LoginResponseDTO(
                "token-exemplo",
                "Bearer",
                3600,
                false
        );

        when(authenticationService.authenticate(any(LoginRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth-service/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token-exemplo"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.mustChangePassword").value(false));

        verify(authenticationService).authenticate(any(LoginRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectRegistrationWithInvalidEmail() throws Exception {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo",
                "email-invalido",
                "senha123"
        );

        mockMvc.perform(post("/auth-service/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    @Test
    void shouldRejectLoginWithBlankEmail() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO(
                "",
                "senha123"
        );

        mockMvc.perform(post("/auth-service/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authenticationService);
    }
}
