package com.nexus.backend.dtos;

import org.hibernate.validator.constraints.br.CPF;

import com.nexus.backend.enums.TipoColaborador;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ColaboradorEditarRequest(
    String name,
    @CPF String cpf,
    @Email String email,
    String username,
    @Size(min = 8, message = "A senha deve ter no minimo 8 caracteres") String password,
    TipoColaborador tipoColaborador
) {
    
}
