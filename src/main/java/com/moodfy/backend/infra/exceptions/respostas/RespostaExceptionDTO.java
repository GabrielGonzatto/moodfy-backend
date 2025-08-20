package com.moodfy.backend.infra.exceptions.respostas;

import org.springframework.http.HttpStatus;

public record RespostaExceptionDTO(HttpStatus statusName, Integer statusCode, String mensagem) {
}
