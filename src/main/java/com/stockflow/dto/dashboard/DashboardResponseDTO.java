package com.stockflow.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponseDTO(
        long totalProdutos,
        long totalProdutosEstoqueBaixo,
        BigDecimal valorTotalEstoqueCusto,
        BigDecimal valorTotalEstoqueVenda,
        List<ProdutoMaisMovimentadoDTO> produtosMaisMovimentados
) {
}
