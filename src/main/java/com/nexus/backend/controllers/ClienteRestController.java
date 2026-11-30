package com.nexus.backend.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.backend.dtos.ClienteCriarRequest;
import com.nexus.backend.dtos.ClienteCriarResponse;
import com.nexus.backend.dtos.ClienteDeletarResponse;
import com.nexus.backend.dtos.ClienteEditarRequest;
import com.nexus.backend.dtos.ClienteEditarResponse;
import com.nexus.backend.dtos.ClienteListarResponse;
import com.nexus.backend.dtos.ClienteReativarResponse;
import com.nexus.backend.service.ClienteService;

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
@RequestMapping("/clientes")
@RequiredArgsConstructor 
public class ClienteRestController {
    private final ClienteService clienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteCriarResponse criarCliente(@Valid @RequestBody ClienteCriarRequest cliente) {
        return clienteService.criar(cliente);
    }

    @GetMapping
    public List<ClienteListarResponse> listarClientes() {
        return clienteService.listar();
    }

    @GetMapping("/desativados")
    public List<ClienteListarResponse> listarDesativados() {
        return clienteService.listarDesativados();
    }

    @PutMapping("/{id}/editar")
    public ClienteEditarResponse editar(@PathVariable Long id, @Valid @RequestBody ClienteEditarRequest clienteEditarRequest) {
        return clienteService.editar(id, clienteEditarRequest);
    }

    @DeleteMapping("/{id}")
    public ClienteDeletarResponse deletar(@PathVariable Long id) {
        return clienteService.deletar(id);
    }

    @PutMapping("/{id}/reativar")
    public ClienteReativarResponse reativar(@PathVariable Long id) {
        return clienteService.reativar(id);
    }
    
}
