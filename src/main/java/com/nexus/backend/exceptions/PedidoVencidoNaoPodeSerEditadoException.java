package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class PedidoVencidoNaoPodeSerEditadoException extends ErrorResponseException {

    public PedidoVencidoNaoPodeSerEditadoException() {
        super(HttpStatus.FORBIDDEN);
        setDetail("O pedido não pode ser editado pois está vencido. Regularize o pagamento para poder editar");
    }
    
}
