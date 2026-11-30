package com.nexus.backend.dtos;

import java.math.BigDecimal;

import com.nexus.backend.enums.StatusProduto;

import jakarta.validation.constraints.NotBlank;

public record ProdutoEditarRequest(
    @NotBlank String nome,
    String descricao,
    BigDecimal precoVenda,
    BigDecimal precoAluguel,
    StatusProduto statusProduto
) {
    
}
