package com.nexus.backend.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProdutoCriarRequest(
    @NotBlank String nome,
    String descricao,
    @NotNull Long estoque,
    @NotNull BigDecimal precoVenda,
    @NotNull BigDecimal precoAluguel
) 
{} 
