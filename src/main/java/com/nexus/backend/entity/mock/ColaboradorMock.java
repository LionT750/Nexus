package com.nexus.backend.entity.mock;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.nexus.backend.entity.Colaborador;
import com.nexus.backend.enums.TipoColaborador;
import com.nexus.backend.repository.ColaboradorRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ColaboradorMock {

    private final ColaboradorRepository colaboradorRepository;
    private final PasswordEncoder passwordEncoder;

    public void carregar() {
        if (colaboradorRepository.count() > 0)
            return;

        String senhaPadrao = passwordEncoder.encode("nexus123");

        colaboradorRepository.saveAll(List.of(
            Colaborador.builder().name("Marcos Antunes").cpf("15881399803").email("marcos.antunes@nexus.com")
                .username("marcos.antunes").password(senhaPadrao).tipoColaborador(TipoColaborador.GERENTE).build(),
            Colaborador.builder().name("Juliana Prado").cpf("69879730917").email("juliana.prado@nexus.com")
                .username("juliana.prado").password(senhaPadrao).tipoColaborador(TipoColaborador.FINANCEIRO).build(),
            Colaborador.builder().name("Rafael Menezes").cpf("11417075350").email("rafael.menezes@nexus.com")
                .username("rafael.menezes").password(senhaPadrao).tipoColaborador(TipoColaborador.GERENTE).build(),
            Colaborador.builder().name("Camila Duarte").cpf("64556815177").email("camila.duarte@nexus.com")
                .username("camila.duarte").password(senhaPadrao).tipoColaborador(TipoColaborador.FINANCEIRO).build()
        ));
    }
}
