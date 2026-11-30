package com.nexus.backend.dtos;

import org.hibernate.validator.constraints.br.CPF;

import com.nexus.backend.enums.TipoColaborador;

import jakarta.validation.constraints.Email;

public record ColaboradorEditarRequest(
    String name,
    @CPF String cpf,
    @Email String email,
    String username,
    String password,
    TipoColaborador tipoColaborador
) {
    
}
