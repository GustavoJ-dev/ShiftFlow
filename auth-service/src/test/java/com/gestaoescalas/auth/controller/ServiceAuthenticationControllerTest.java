package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.ServiceTokenRequest;
import com.gestaoescalas.auth.service.ServiceAuthenticationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceAuthenticationControllerTest {

    @Mock
    private ServiceAuthenticationService serviceAuthenticationService;

    @InjectMocks
    private ServiceAuthenticationController controller;

    @Test
    void shouldGenerateTokenSuccessfully() {

        ServiceTokenRequest request =
                new ServiceTokenRequest("schedule-service", "secret");

        when(serviceAuthenticationService.authenticate(
                "schedule-service", "secret"))
                .thenReturn("generated-token");

        ResponseEntity<Map<String, String>> response =
                controller.generateToken(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(
                "generated-token",
                response.getBody().get("access_token")
        );

        verify(serviceAuthenticationService)
                .authenticate("schedule-service", "secret");
    }
}
