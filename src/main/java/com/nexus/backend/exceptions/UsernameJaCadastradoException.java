package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class UsernameJaCadastradoException extends ErrorResponseException {

    public UsernameJaCadastradoException(String username) {
        super(HttpStatus.CONFLICT);
        setDetail("O username informado: " + username + " já está cadastrado em outro colaborador");
    }
    
}
