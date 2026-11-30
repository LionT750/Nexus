package com.nexus.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.nexus.backend.enums.StatusAprovacaoCredito;
import com.nexus.backend.enums.StatusPedido;

public record ResolverSolicitacaoCreditoResponse(
    Long id,
    String cnpjCliente,
    String nomeColaborador,
    BigDecimal valorTotal,
    BigDecimal valorCreditoSolicitado,
    StatusAprovacaoCredito statusAprovacaoCredito,
    StatusPedido statusPedido,
    LocalDate dataAtualizacaoCredito
) {
    
}
