package com.gestaoescalas.auth.config;

import com.gestaoescalas.auth.service.CustomUserDetailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticationConfigTest {

    @Mock
    private CustomUserDetailService userDetailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationConfig authenticationConfig;


    @Test
    void shouldCreateAuthenticationProvider(){


        DaoAuthenticationProvider provider = authenticationConfig.authenticationProvider();

        assertNotNull(provider);
    }

    @Test
    void shouldCreateAuthenticationManager() throws Exception{

        AuthenticationManager expectedManager = mock(AuthenticationManager.class);

        AuthenticationConfiguration configuration = mock(AuthenticationConfiguration.class);

        when(configuration.getAuthenticationManager()).thenReturn(expectedManager);

        AuthenticationManager manager = authenticationConfig.authenticationManager(configuration);

        assertNotNull(manager);
        assertSame(expectedManager, manager);

        verify(configuration).getAuthenticationManager();
    }
}
