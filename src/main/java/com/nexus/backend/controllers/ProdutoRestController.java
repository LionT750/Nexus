package com.nexus.backend.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.backend.dtos.ItemPedidoListarAlugueisResponse;
import com.nexus.backend.dtos.ProdutoAdicionarEstoqueRequest;
import com.nexus.backend.dtos.ProdutoAdicionarEstoqueResponse;
import com.nexus.backend.dtos.ProdutoCriarRequest;
import com.nexus.backend.dtos.ProdutoCriarResponse;
import com.nexus.backend.dtos.ProdutoDeletarResponse;
import com.nexus.backend.dtos.ProdutoEditarRequest;
import com.nexus.backend.dtos.ProdutoEditarResponse;
import com.nexus.backend.dtos.ProdutoListarResponse;
import com.nexus.backend.service.ProdutoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController 
@RequestMapping("/produtos")
@RequiredArgsConstructor 
public class ProdutoRestController {
    private final ProdutoService produtoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoCriarResponse criarProduto(@Valid @RequestBody ProdutoCriarRequest produto) {
        return produtoService.criar(produto);
    }

    @GetMapping
    public List<ProdutoListarResponse> listarClientes() {
        return produtoService.listar();
    }

    @GetMapping("/desativados")
    public List<ProdutoListarResponse> listarDesativados() {
        return produtoService.listarDesativados();
    }

    @GetMapping("/listarAlugados")
    public List<ItemPedidoListarAlugueisResponse> listarAlugados() {
        return produtoService.listarAlugados();
    }

    @PutMapping("/adicionarEstoque")
    public ProdutoAdicionarEstoqueResponse adicionarEstoque(@Valid @RequestBody ProdutoAdicionarEstoqueRequest produtoAdicionarEstoqueRequest) {
        return produtoService.adicionarEstoque(produtoAdicionarEstoqueRequest);
    }

    @PutMapping("/{id}/editar")
    public ProdutoEditarResponse editar(@PathVariable Long id, @Valid @RequestBody ProdutoEditarRequest produtoEditarRequest) {
        return produtoService.editar(id, produtoEditarRequest);
    }

    @DeleteMapping("/{id}")
    public ProdutoDeletarResponse deletar(@PathVariable Long id) {
        return produtoService.deletar(id);
    }

    @PutMapping("/{id}/reativar")
    public ProdutoListarResponse reativar(@PathVariable Long id) {
        return produtoService.reativar(id);
    }
    
}
