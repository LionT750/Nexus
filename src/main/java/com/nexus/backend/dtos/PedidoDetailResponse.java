package com.nexus.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.nexus.backend.enums.ModalidadePagamento;
import com.nexus.backend.enums.StatusAprovacaoCredito;
import com.nexus.backend.enums.StatusAprovacaoDesconto;
import com.nexus.backend.enums.StatusPedido;

public record PedidoDetailResponse(
    
    Long id,

    String descricao,

    BigDecimal valorTotal,

    BigDecimal descontoSolicitado,

    BigDecimal descontoAutorizado,

    BigDecimal valorCreditoSolicitado,

    LocalDate dataCriacao,

    LocalDate dataVencimento,

    LocalDate dataAtualizacaoDesconto,

    LocalDate dataAtualizacaoCredito,

    StatusPedido statusPedido,

    StatusAprovacaoDesconto statusAprovacaoDesconto,

    StatusAprovacaoCredito statusAprovacaoCredito,

    ModalidadePagamento modalidadePagamento,

    ClienteCriarResponse cliente,

    ColaboradorCriarResponse colaboradorDesconto,

    ColaboradorCriarResponse colaboradorCredito,

    List<ItemPedidoDetailResponse> itensPedido

) {
    
}
