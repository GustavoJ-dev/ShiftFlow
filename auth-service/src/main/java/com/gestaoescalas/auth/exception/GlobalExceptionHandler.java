package com.gestaoescalas.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handler global responsável por interceptar exceções da aplicação
 * e convertê-las em respostas HTTP padronizadas.
 *
 * Centraliza o tratamento de exceções de negócio e erros de validação,
 * evitando a necessidade de implementar esse tratamento individualmente
 * nos controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata exceções relacionadas às regras de negócio.
     *
     * @param exception exceção de negócio lançada pela aplicação
     * @return resposta HTTP 409 Conflict contendo a mensagem do erro
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(BusinessException exception){

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata erros de validação dos argumentos recebidos pelas requisições.
     *
     * Agrupa as mensagens de validação por campo e retorna uma resposta
     * HTTP 400 Bad Request com os detalhes dos erros encontrados.
     *
     * @param exception exceção contendo os erros de validação
     * @return resposta HTTP 400 com uma mensagem geral e os erros por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception){

        Map<String, String> erros = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage(),
                        (first, second) -> first
                ));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "message", "Erro de validação dos dados", "errors", erros
                ));
    }
}
