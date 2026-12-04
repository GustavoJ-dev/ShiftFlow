package com.gestaoescalas.auth.exception;

public class EmailAlreadyExistsException extends BusinessException {

    public EmailAlreadyExistsException(String email) {

        super("Já existe um colaborador cadastrado com o e-mail: " + email);
    }
}
