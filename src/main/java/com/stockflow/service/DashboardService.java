package com.stockflow.service;

import com.stockflow.dto.dashboard.DashboardResponseDTO;
import com.stockflow.dto.dashboard.ProdutoMaisMovimentadoDTO;
import com.stockflow.repository.MovimentacaoRepository;
import com.stockflow.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agrega indicadores gerenciais do estoque para exibição em dashboard:
 * total de produtos, produtos com estoque baixo, valor total do estoque
 * (a custo e a venda) e o ranking dos produtos mais movimentados.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int TOP_PRODUTOS_MOVIMENTADOS = 5;

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    @Transactional(readOnly = true)
    public DashboardResponseDTO gerar() {
        long totalProdutos = produtoRepository.count();
        long totalEstoqueBaixo = produtoRepository.countProdutosComEstoqueBaixo();

        var produtosMaisMovimentados = movimentacaoRepository
                .findProdutosMaisMovimentados(PageRequest.of(0, TOP_PRODUTOS_MOVIMENTADOS))
                .stream()
                .map(p -> new ProdutoMaisMovimentadoDTO(p.getProdutoId(), p.getSku(), p.getNome(), p.getTotal()))
                .toList();

        return new DashboardResponseDTO(
                totalProdutos,
                totalEstoqueBaixo,
                produtoRepository.calcularValorTotalEstoqueCusto(),
                produtoRepository.calcularValorTotalEstoqueVenda(),
                produtosMaisMovimentados
        );
    }
}
