package com.stockflow.dto.alerta;

public record AlertaEstoqueDTO(
        Long produtoId,
        String sku,
        String nome,
        String categoria,
        Integer quantidadeAtual,
        Integer estoqueMinimo,
        Integer quantidadeFaltante
) {
}
