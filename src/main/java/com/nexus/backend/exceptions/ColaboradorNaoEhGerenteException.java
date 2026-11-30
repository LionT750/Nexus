package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class ColaboradorNaoEhGerenteException extends ErrorResponseException {

    public ColaboradorNaoEhGerenteException(String nomeColaborador) {
        super(HttpStatus.FORBIDDEN);
        setDetail("A operação não foi executada pois o colaborador informado: " + nomeColaborador + " não é um gerente");
    }
    
}
