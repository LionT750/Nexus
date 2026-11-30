package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class ProdutoJaCadastradoException extends ErrorResponseException {

    public ProdutoJaCadastradoException(String nome) {
        super(HttpStatus.CONFLICT);
        setDetail("Já existe um produto ativo com o nome: " + nome);
    }

}
