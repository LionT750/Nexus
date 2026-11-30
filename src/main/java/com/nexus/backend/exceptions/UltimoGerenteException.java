package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class UltimoGerenteException extends ErrorResponseException {

    public UltimoGerenteException() {
        super(HttpStatus.CONFLICT);
        setDetail("A operação deixaria o sistema sem nenhum gerente ativo. Cadastre ou reative outro gerente antes");
    }

}
