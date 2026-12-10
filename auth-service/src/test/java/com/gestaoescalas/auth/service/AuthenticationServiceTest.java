package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import com.gestaoescalas.auth.dto.LoginRequestDTO;
import com.gestaoescalas.auth.dto.LoginResponseDTO;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.UnexpectedAuthenticationPrincipalException;
import com.gestaoescalas.auth.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void shouldAuthenticateSuccessfullyAndGenerateToken() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "12345678"
        );

        CustomUserDetails userDetails = mock(CustomUserDetails.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtProperties.expiration()).thenReturn(900L);

        when(userDetails.getEmployeeId()).thenReturn(1L);
        when(userDetails.getUsername()).thenReturn("gustavo@email.com");
        when(userDetails.getRole()).thenReturn(Role.EMPLOYEE.name());
        when(userDetails.isMustChangePassword()).thenReturn(false);

        when(jwtService.generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        )).thenReturn("fake-jwt-token");

        LoginResponseDTO response = authenticationService.authenticate(request);

        assertNotNull(response);
        assertEquals("fake-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertFalse(response.mustChangePassword());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(jwtService).generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        );
    }

    @Test
    void shouldThrowExceptionWhenPrincipalIsUnexpected() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "12345678"
        );

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn("unexpected-principal");

        assertThrows(
                UnexpectedAuthenticationPrincipalException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
    }

    @Test
    void shouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {

        var request = new LoginRequestDTO(
                "usuario@email.com",
                "senha"
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new UsernameNotFoundException("Colaborador não encontrado."));

        assertThrows(
                UsernameNotFoundException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
