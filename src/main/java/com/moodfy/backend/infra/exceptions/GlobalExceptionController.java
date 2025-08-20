package com.moodfy.backend.infra.exceptions;



import com.moodfy.backend.infra.exceptions.customExceptions.ArgumentoInvalidoException;
import com.moodfy.backend.infra.exceptions.respostas.RespostaExceptionDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.nio.file.AccessDeniedException;

@ControllerAdvice
public class GlobalExceptionController {

    // Tratamento específico para erros CORS
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<RespostaExceptionDTO> handleCorsError(HttpRequestMethodNotSupportedException ex) {
        return new ResponseEntity<>(new RespostaExceptionDTO(HttpStatus.FORBIDDEN, HttpStatus.FORBIDDEN.value(), "Requisição bloqueada."), HttpStatus.FORBIDDEN);
    }

    // Tratamento para AccessDeniedException (erros de autenticação/autorização)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RespostaExceptionDTO> handleAccessDeniedException(AccessDeniedException ex) {
        return new ResponseEntity<>(new RespostaExceptionDTO(HttpStatus.UNAUTHORIZED, HttpStatus.UNAUTHORIZED.value(), "Acesso negado."), HttpStatus.UNAUTHORIZED);
    }

    // Tratamento de erro genérico
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaExceptionDTO> handleGenericException(Exception ex) {
        return new ResponseEntity<>(new RespostaExceptionDTO(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno no servidor."), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Tratamento personalizado (falha de dados)
    @ExceptionHandler(ArgumentoInvalidoException.class)
    public ResponseEntity<RespostaExceptionDTO> handleArgumentoInvalidoException(ArgumentoInvalidoException ex) {
        return new ResponseEntity<>(
                new RespostaExceptionDTO(HttpStatus.BAD_REQUEST, HttpStatus.BAD_REQUEST.value(), ex.getMessage()),
                HttpStatus.BAD_REQUEST
        );
    }
}
