package com.moodfy.backend.infra.exceptions.customExceptions;

import org.springframework.security.authentication.BadCredentialsException;

public class ArgumentoInvalidoException extends BadCredentialsException {
    public ArgumentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
