package com.stockflow.dto.dashboard;

public record ProdutoMaisMovimentadoDTO(
        Long produtoId,
        String sku,
        String nome,
        Long totalMovimentado
) {
}
