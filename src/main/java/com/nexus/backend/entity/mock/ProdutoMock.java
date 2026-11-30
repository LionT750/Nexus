package com.nexus.backend.entity.mock;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.nexus.backend.entity.Produto;
import com.nexus.backend.enums.StatusProduto;
import com.nexus.backend.repository.ProdutoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProdutoMock {

    private final ProdutoRepository produtoRepository;

    public void carregar() {
        if (produtoRepository.count() > 0)
            return;

        produtoRepository.saveAll(List.of(
            produto("Notebook Dell Latitude 14", "Notebook corporativo i5 com 16GB de RAM", 25, "3890.00", "145.00", StatusProduto.DISPONIVEL),
            produto("Monitor LG 24", "Monitor IPS Full HD 24 polegadas", 60, "720.00", "35.00", StatusProduto.DISPONIVEL),
            produto("Impressora Multifuncional HP", "Impressora laser colorida com scanner", 8, "3250.00", "180.00", StatusProduto.DISPONIVEL),
            produto("Teclado Mecanico Logitech", "Teclado ABNT2 com iluminacao", 15, "529.90", "60.00", StatusProduto.DISPONIVEL),
            produto("Projetor Epson PowerLite", "Projetor Full HD 3500 lumens", 4, "5890.00", "320.00", StatusProduto.DISPONIVEL),
            produto("Nobreak APC 1500VA", "Nobreak senoidal 1500VA", 3, "1890.00", "90.00", StatusProduto.DISPONIVEL),
            produto("Webcam Logitech C920", "Webcam Full HD 1080p", 12, "590.00", "25.00", StatusProduto.DISPONIVEL),
            produto("Headset Jabra Evolve 40", "Headset com cancelamento de ruido", 0, "780.00", "40.00", StatusProduto.INDISPONIVEL),
            produto("Dock Station USB-C", "Dock station 12 em 1", 1, "950.00", "55.00", StatusProduto.DISPONIVEL),
            produto("Telefone IP (linha antiga)", "Descontinuado", 2, "49.90", "5.00", StatusProduto.DESATIVADO)
        ));
    }

    private Produto produto(String nome, String descricao, long estoque,
                            String precoVenda, String precoAluguel, StatusProduto status) {
        return Produto.builder()
            .nome(nome)
            .descricao(descricao)
            .estoque(estoque)
            .precoVenda(new BigDecimal(precoVenda))
            .precoAluguel(new BigDecimal(precoAluguel))
            .statusProduto(status)
            .build();
    }
}
