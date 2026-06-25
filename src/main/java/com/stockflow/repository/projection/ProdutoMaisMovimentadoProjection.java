package com.stockflow.repository.projection;

/**
 * Projeção utilizada pela consulta de produtos mais movimentados no dashboard.
 */
public interface ProdutoMaisMovimentadoProjection {

    Long getProdutoId();

    String getSku();

    String getNome();

    Long getTotal();
}
