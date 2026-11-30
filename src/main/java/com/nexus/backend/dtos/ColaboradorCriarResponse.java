package com.nexus.backend.dtos;

import com.nexus.backend.enums.TipoColaborador;

public record ColaboradorCriarResponse (
    Long id,
    String name,
    String cpf,
    String email,
    String username,
    TipoColaborador tipoColaborador
) {
    
}
