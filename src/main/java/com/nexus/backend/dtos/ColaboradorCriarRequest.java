package com.nexus.backend.dtos;

import org.hibernate.validator.constraints.br.CPF;

import com.nexus.backend.enums.TipoColaborador;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ColaboradorCriarRequest (
    @NotBlank String name,
    @CPF @NotNull String cpf,
    @Email @NotNull String email,
    @NotBlank String username,
    @NotBlank @Size(min = 8, message = "A senha deve ter no minimo 8 caracteres") String password,
    @NotNull TipoColaborador tipoColaborador
) {
    
}
