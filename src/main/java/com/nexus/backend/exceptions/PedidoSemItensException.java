package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class PedidoSemItensException extends ErrorResponseException {

    public PedidoSemItensException() {
        super(HttpStatus.BAD_REQUEST);
        setDetail("O pedido precisa ter pelo menos um item");
    }

}
