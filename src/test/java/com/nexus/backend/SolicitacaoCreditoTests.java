package com.nexus.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nexus.backend.dtos.ResolverSolicitacaoCreditoRequest;
import com.nexus.backend.entity.Cliente;
import com.nexus.backend.entity.Colaborador;
import com.nexus.backend.entity.Pedido;
import com.nexus.backend.enums.ModalidadePagamento;
import com.nexus.backend.enums.StatusAprovacaoCredito;
import com.nexus.backend.enums.StatusAprovacaoDesconto;
import com.nexus.backend.enums.StatusPedido;
import com.nexus.backend.enums.TipoColaborador;
import com.nexus.backend.exceptions.ColaboradorNaoEhFinanceiroException;
import com.nexus.backend.exceptions.SolicitacaoCreditoNaoPodeSerResolvidaException;
import com.nexus.backend.mappers.PedidoMapper;
import com.nexus.backend.repository.ClienteRepository;
import com.nexus.backend.repository.ColaboradorRepository;
import com.nexus.backend.repository.PedidoRepository;
import com.nexus.backend.service.PedidoService;

@ExtendWith(MockitoExtension.class)
public class SolicitacaoCreditoTests {

    @Mock
    PedidoRepository pedidoRepository;

    @Mock
    ColaboradorRepository colaboradorRepository;

    @Mock
    ClienteRepository clienteRepository;

    @Mock
    PedidoMapper pedidoMapper;

    @InjectMocks
    PedidoService pedidoService;

    @Test
    void resolverSolicitacaoCreditoMustThrowWhenColaboradorIsNotFinanceiro() {

        ResolverSolicitacaoCreditoRequest fixtureResolucao = new ResolverSolicitacaoCreditoRequest(
            StatusAprovacaoCredito.APROVADO);

        Colaborador gerente = Colaborador.builder().id(4L).name("Marcos Antunes").username("marcos.antunes")
            .tipoColaborador(TipoColaborador.GERENTE).build();

        when(pedidoRepository.findById(9L)).thenReturn(Optional.of(new Pedido()));
        when(colaboradorRepository.findByUsername("marcos.antunes")).thenReturn(Optional.of(gerente));

        assertThrows(ColaboradorNaoEhFinanceiroException.class,
            () -> pedidoService.resolverSolicitacaoCredito(9L, "marcos.antunes", fixtureResolucao));
    }

    @Test
    void resolverSolicitacaoCreditoReprovadoMustCancelPedido() {

        ResolverSolicitacaoCreditoRequest fixtureResolucao = new ResolverSolicitacaoCreditoRequest(
            StatusAprovacaoCredito.REPROVADO);

        Colaborador financeiro = Colaborador.builder().id(4L).name("Juliana Prado").username("juliana.prado")
            .tipoColaborador(TipoColaborador.FINANCEIRO).build();
        Cliente cliente = Cliente.builder().id(1L).limiteDeCredito(new BigDecimal("1000.00")).build();
        Pedido pedidoFixture = pedidoComCreditoPendente(cliente);

        when(pedidoRepository.findById(9L)).thenReturn(Optional.of(pedidoFixture));
        when(colaboradorRepository.findByUsername("juliana.prado")).thenReturn(Optional.of(financeiro));

        pedidoService.resolverSolicitacaoCredito(9L, "juliana.prado", fixtureResolucao);

        assertEquals(StatusPedido.REJEITADO, pedidoFixture.getStatusPedido());
        assertEquals(StatusAprovacaoCredito.REPROVADO, pedidoFixture.getStatusAprovacaoCredito());
        assertEquals(new BigDecimal("1000.00"), cliente.getLimiteDeCredito());
    }

    @Test
    void resolverSolicitacaoCreditoAprovadoMustRaiseLimiteAndReserveValor() {

        ResolverSolicitacaoCreditoRequest fixtureResolucao = new ResolverSolicitacaoCreditoRequest(
            StatusAprovacaoCredito.APROVADO);

        Colaborador financeiro = Colaborador.builder().id(4L).name("Juliana Prado").username("juliana.prado")
            .tipoColaborador(TipoColaborador.FINANCEIRO).build();
        Cliente cliente = Cliente.builder().id(1L).limiteDeCredito(new BigDecimal("1000.00")).build();
        Pedido pedidoFixture = pedidoComCreditoPendente(cliente);

        when(pedidoRepository.findById(9L)).thenReturn(Optional.of(pedidoFixture));
        when(colaboradorRepository.findByUsername("juliana.prado")).thenReturn(Optional.of(financeiro));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        pedidoService.resolverSolicitacaoCredito(9L, "juliana.prado", fixtureResolucao);

        assertEquals(StatusPedido.PENDENTE, pedidoFixture.getStatusPedido());
        assertEquals(StatusAprovacaoCredito.APROVADO, pedidoFixture.getStatusAprovacaoCredito());
        assertEquals(new BigDecimal("0.00"), cliente.getLimiteDeCredito());
    }

    @Test
    void resolverSolicitacaoCreditoMustThrowWhenNotPending() {

        ResolverSolicitacaoCreditoRequest fixtureResolucao = new ResolverSolicitacaoCreditoRequest(
            StatusAprovacaoCredito.APROVADO);

        Colaborador financeiro = Colaborador.builder().id(4L).name("Juliana Prado").username("juliana.prado")
            .tipoColaborador(TipoColaborador.FINANCEIRO).build();
        Pedido pedidoFixture = new Pedido();
        pedidoFixture.setStatusAprovacaoCredito(StatusAprovacaoCredito.REPROVADO);

        when(pedidoRepository.findById(9L)).thenReturn(Optional.of(pedidoFixture));
        when(colaboradorRepository.findByUsername("juliana.prado")).thenReturn(Optional.of(financeiro));

        assertThrows(SolicitacaoCreditoNaoPodeSerResolvidaException.class,
            () -> pedidoService.resolverSolicitacaoCredito(9L, "juliana.prado", fixtureResolucao));
    }

    private Pedido pedidoComCreditoPendente(Cliente cliente) {

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setItemsPedido(new ArrayList<>());
        pedido.setModalidadePagamento(ModalidadePagamento.A_PRAZO);
        pedido.setStatusPedido(StatusPedido.PENDENTE);
        pedido.setStatusAprovacaoDesconto(StatusAprovacaoDesconto.NAO_SOLICITADO);
        pedido.setStatusAprovacaoCredito(StatusAprovacaoCredito.PENDENTE);
        pedido.setDescontoSolicitado(BigDecimal.ZERO);
        pedido.setDescontoAutorizado(BigDecimal.ZERO);
        pedido.setValorTotal(new BigDecimal("1500.00"));
        pedido.setValorCreditoSolicitado(new BigDecimal("500.00"));

        return pedido;
    }

}
