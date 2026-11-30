package com.nexus.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

import com.nexus.backend.enums.StatusProduto;

public class ProdutoIndisponivelException extends ErrorResponseException {

    public ProdutoIndisponivelException(String nomeProduto, StatusProduto status) {
        super(HttpStatus.CONFLICT);
        setDetail("O produto " + nomeProduto + " não está disponível para pedidos. Status atual: " + status);
    }

}
