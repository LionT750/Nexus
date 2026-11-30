package com.nexus.backend.dtos;

import java.math.BigDecimal;

public record SolicitacaoCreditoListarResponse (
    Long id,
    String cnpjCliente,
    BigDecimal valorTotal,
    BigDecimal valorCreditoSolicitado

) {
    
}
