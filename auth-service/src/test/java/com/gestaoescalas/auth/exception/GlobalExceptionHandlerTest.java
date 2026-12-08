package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleBusinessException() {

        BusinessException exception =
                new BusinessException("Erro de negócio");

        ResponseEntity<Map<String, String>> response =
                handler.handleBusinessException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Erro de negócio",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleValidationException() throws NoSuchMethodException {

        Object target = new Object();
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "target");

        bindingResult.addError(
                new FieldError(
                        "target",
                        "email",
                        "email inválido"
                )
        );

        MethodParameter methodParameter =
                new MethodParameter(
                        GlobalExceptionHandlerTest.class
                                .getDeclaredMethod("dummyMethod"),
                        -1
                );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(
                "Erro de validação dos dados",
                response.getBody().get("message")
        );

        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("email inválido", errors.get("email"));
    }

    @Test
    void shouldKeepFirstValidationMessageWhenFieldHasMultipleErrors()
            throws NoSuchMethodException {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "target");

        bindingResult.addError(
                new FieldError("target", "email", "Email obrigatório")
        );

        bindingResult.addError(
                new FieldError("target", "email", "Email inválido")
        );

        MethodParameter methodParameter =
                new MethodParameter(
                        GlobalExceptionHandlerTest.class
                                .getDeclaredMethod("dummyMethod"),
                        -1
                );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("Email obrigatório", errors.get("email"));
    }

    void dummyMethod() {
    }
}

