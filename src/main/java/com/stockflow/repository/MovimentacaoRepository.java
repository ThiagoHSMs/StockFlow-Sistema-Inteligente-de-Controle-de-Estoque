package com.stockflow.repository;

import com.stockflow.entity.Movimentacao;
import com.stockflow.repository.projection.ProdutoMaisMovimentadoProjection;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long>, JpaSpecificationExecutor<Movimentacao> {

    @Query("""
            SELECT m.produto.id AS produtoId, m.produto.sku AS sku, m.produto.nome AS nome, SUM(m.quantidade) AS total
            FROM Movimentacao m
            GROUP BY m.produto.id, m.produto.sku, m.produto.nome
            ORDER BY SUM(m.quantidade) DESC
            """)
    List<ProdutoMaisMovimentadoProjection> findProdutosMaisMovimentados(Pageable pageable);
}
