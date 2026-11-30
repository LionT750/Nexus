package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class SolicitacaoCreditoNaoPodeSerResolvidaException extends ErrorResponseException {
 
    public SolicitacaoCreditoNaoPodeSerResolvidaException(String mensagem) {
        super(HttpStatus.CONFLICT);
        setDetail(mensagem);
    }
}
