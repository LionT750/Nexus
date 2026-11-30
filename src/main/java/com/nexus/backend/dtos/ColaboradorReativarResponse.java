package com.nexus.backend.dtos;

import com.nexus.backend.enums.TipoColaborador;

public record ColaboradorReativarResponse(
    String name,
    String cpf,
    String email,
    TipoColaborador tipoColaborador,
    boolean excluido
) {
    
}
