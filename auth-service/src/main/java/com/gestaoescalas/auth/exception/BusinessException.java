package com.gestaoescalas.auth.exception;

/**
 * Exceção de negócio utilizada para representar erros relacionados
 * às regras e validações específicas da aplicação.
 *
 * Permite informar uma mensagem descritiva e, opcionalmente,
 * preservar a causa original da exceção.
 */
public class BusinessException extends RuntimeException {

    /**
     * Cria uma exceção de negócio com uma mensagem descritiva.
     *
     * @param message mensagem que descreve o erro ocorrido
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * Cria uma exceção de negócio com uma mensagem e sua causa original.
     *
     * @param message mensagem que descreve o erro ocorrido
     * @param cause exceção original que provocou o erro
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
