package com.nexus.backend.entity.mock;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.nexus.backend.entity.Cliente;
import com.nexus.backend.enums.ClienteClassificao;
import com.nexus.backend.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClienteMock {

    private final ClienteRepository clienteRepository;

    public void carregar() {
        if (clienteRepository.count() > 0)
            return;

        clienteRepository.saveAll(List.of(
            Cliente.builder().name("Escritorio Contabil Horizonte Ltda").cnpj("88447294000145")
                .telefone("(48) 3622-1001").email("compras@horizontecontabil.com.br")
                .limiteDeCredito(new BigDecimal("50000.00")).classificacao(ClienteClassificao.VIP).build(),

            Cliente.builder().name("Advocacia Sul Associados").cnpj("05576169000108")
                .telefone("(48) 3622-2002").email("financeiro@suladvocacia.com.br")
                .limiteDeCredito(new BigDecimal("20000.00")).classificacao(ClienteClassificao.VIP).build(),

            Cliente.builder().name("Silva Consultoria ME").cnpj("87168976000156")
                .telefone("(48) 99911-3003").email("contato@silvaconsultoria.com.br")
                .limiteDeCredito(new BigDecimal("8000.00")).classificacao(ClienteClassificao.NORMAL).build(),

            Cliente.builder().name("Papelaria Bom Preco Ltda").cnpj("84697880000197")
                .telefone("(48) 99922-4004").email("adm@bomprecopapelaria.com.br")
                .limiteDeCredito(new BigDecimal("1500.00")).classificacao(ClienteClassificao.NORMAL).build(),

            Cliente.builder().name("Ze Design Grafico ME").cnpj("93208196000195")
                .telefone("(48) 99933-5005").email("ze@zedesign.com.br")
                .limiteDeCredito(BigDecimal.ZERO).classificacao(ClienteClassificao.NORMAL).build(),

            Cliente.builder().name("Tubarao Locadora de Equipamentos").cnpj("72731778000181")
                .telefone("(48) 3622-6006").email("eventos@tubaraoequipamentos.com.br")
                .limiteDeCredito(BigDecimal.ZERO).classificacao(ClienteClassificao.VIP).build()
        ));
    }
}
