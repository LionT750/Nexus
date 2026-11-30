package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class ColaboradorNaoEhFinanceiroException extends ErrorResponseException {

    public ColaboradorNaoEhFinanceiroException(String nomeColaborador) {
        super(HttpStatus.FORBIDDEN);
        setDetail("A operação não foi executada pois o colaborador informado: " + nomeColaborador + " não é do financeiro");
    }
    
}
