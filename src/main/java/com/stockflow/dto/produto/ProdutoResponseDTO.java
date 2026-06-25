package com.stockflow.dto.produto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representação de um produto retornada pela API.
 */
public record ProdutoResponseDTO(
        Long id,
        String sku,
        String nome,
        String descricao,
        String categoria,
        BigDecimal precoCompra,
        BigDecimal precoVenda,
        Integer quantidadeAtual,
        Integer estoqueMinimo,
        boolean estoqueBaixo,
        LocalDateTime dataCadastro
) {
}
