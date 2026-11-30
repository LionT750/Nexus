package com.nexus.backend.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.hibernate.validator.constraints.br.CNPJ;

import com.nexus.backend.dtos.PedidoCriarRequest;
import com.nexus.backend.dtos.PedidoCriarResponse;
import com.nexus.backend.dtos.PedidoDeletarResponse;
import com.nexus.backend.dtos.PedidoDetailResponse;
import com.nexus.backend.dtos.PedidoDevolverResponse;
import com.nexus.backend.dtos.PedidoEditarRequest;
import com.nexus.backend.dtos.PedidoFinalizarResponse;
import com.nexus.backend.dtos.PedidoListarResponse;
import com.nexus.backend.dtos.PedidoPorClienteRequest;
import com.nexus.backend.dtos.ResolverSolicitacaoCreditoRequest;
import com.nexus.backend.dtos.ResolverSolicitacaoCreditoResponse;
import com.nexus.backend.dtos.ResolverSolicitacaoDescontoRequest;
import com.nexus.backend.dtos.ResolverSolicitacaoDescontoResponse;
import com.nexus.backend.dtos.SolicitacaoCreditoListarResponse;
import com.nexus.backend.dtos.SolicitacaoDescontoListarResponse;
import com.nexus.backend.service.PedidoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;




@RestController 
@RequestMapping("/pedidos")
@RequiredArgsConstructor 
public class PedidoRestController {
    private final PedidoService pedidoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoCriarResponse criarPedido(@Valid @RequestBody PedidoCriarRequest pedido) {
        return pedidoService.criar(pedido);
    }


    @GetMapping("/{id}")
    public PedidoDetailResponse buscarPedidoPorId(@PathVariable Long id) {
        return pedidoService.buscarPedidoPorId(id);
    }
    

    @GetMapping
    public List<PedidoListarResponse> listarPedidos() {
        return pedidoService.listar();
    }

   
    
    @GetMapping("/vencidosEmAberto")
    public List<PedidoListarResponse> listarPedidosVencidosEmAberto() {
        return pedidoService.listarPedidosVencidosEmAberto();
    }

    @GetMapping("/solicitacoesDescontoEmAberto")
    public List<SolicitacaoDescontoListarResponse> listarPedidosComSolicitacaoDescontoAberta() {
        return pedidoService.listarPedidosComSolicitacaoDescontoAberta();
    }

    @GetMapping("/solicitacoesCreditoEmAberto")
    public List<SolicitacaoCreditoListarResponse> listarPedidosComSolicitacaoCreditoAberta() {
        return pedidoService.listarPedidosComSolicitacaoCreditoAberta();
    }


    @GetMapping("/cliente")
    public List<PedidoListarResponse> listarPedidosDoCliente(@Valid @RequestParam(required = false) Long idCliente,@Valid @RequestParam(required = false) @Email String emailCliente,@Valid @RequestParam(required = false) @CNPJ(format = CNPJ.Format.ALPHANUMERIC) String cnpjCliente) {
        PedidoPorClienteRequest dto = new PedidoPorClienteRequest(idCliente, cnpjCliente, emailCliente);
        return pedidoService.listarPedidosDoCliente(dto);
    }

    @PutMapping("/{id}/editar")
    public PedidoDetailResponse editarPedido(@PathVariable Long id, @Valid @RequestBody PedidoEditarRequest pedidoEditarRequest) {
        return pedidoService.editarPedido(id, pedidoEditarRequest);
    }

    @PutMapping("/{id}/desconto")
    public ResolverSolicitacaoDescontoResponse resolverSolicitacaoDesconto(@PathVariable Long id, @Valid @RequestBody ResolverSolicitacaoDescontoRequest resolverSolicitacaoDescontoRequest, Authentication authentication) {
        return pedidoService.resolverSolicitacaoDesconto(id, authentication.getName(), resolverSolicitacaoDescontoRequest);
    }

    @PutMapping("/{id}/credito")
    public ResolverSolicitacaoCreditoResponse resolverSolicitacaoCredito(@PathVariable Long id, @Valid @RequestBody ResolverSolicitacaoCreditoRequest resolverSolicitacaoCreditoRequest, Authentication authentication) {
        return pedidoService.resolverSolicitacaoCredito(id, authentication.getName(), resolverSolicitacaoCreditoRequest);
    }

    @PutMapping("/{id}/finalizar")
    public PedidoFinalizarResponse finalizarPedido(@PathVariable Long id) {
        return pedidoService.finalizarPedido(id);
    }

    @PutMapping("/{id}/devolucao")
    public PedidoDevolverResponse devolverAlugueis(@PathVariable Long id) {
        return pedidoService.devolverAlugueis(id);
    }
    
    @DeleteMapping("/{id}")
    public PedidoDeletarResponse deletar(@PathVariable Long id) {
        return pedidoService.deletar(id);
    }
    


}
