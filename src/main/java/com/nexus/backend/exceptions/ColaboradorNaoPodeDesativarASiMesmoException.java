package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class ColaboradorNaoPodeDesativarASiMesmoException extends ErrorResponseException {

    public ColaboradorNaoPodeDesativarASiMesmoException() {
        super(HttpStatus.CONFLICT);
        setDetail("O colaborador não pode desativar a si mesmo");
    }

}
