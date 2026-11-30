package com.nexus.backend.dtos;

import com.nexus.backend.enums.StatusAprovacaoCredito;

import jakarta.validation.constraints.NotNull;

public record ResolverSolicitacaoCreditoRequest(
    @NotNull Long idColaborador,
    @NotNull StatusAprovacaoCredito statusAprovacaoCredito
) {
    
}
