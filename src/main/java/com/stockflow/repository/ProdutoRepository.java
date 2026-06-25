package com.stockflow.repository;

import com.stockflow.entity.Produto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {

    Optional<Produto> findBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    @Query("SELECT p FROM Produto p WHERE p.quantidadeAtual <= p.estoqueMinimo ORDER BY p.nome")
    List<Produto> findProdutosComEstoqueBaixo();

    @Query("SELECT COUNT(p) FROM Produto p WHERE p.quantidadeAtual <= p.estoqueMinimo")
    long countProdutosComEstoqueBaixo();

    @Query("SELECT COALESCE(SUM(p.quantidadeAtual * p.precoCompra), 0) FROM Produto p")
    BigDecimal calcularValorTotalEstoqueCusto();

    @Query("SELECT COALESCE(SUM(p.quantidadeAtual * p.precoVenda), 0) FROM Produto p")
    BigDecimal calcularValorTotalEstoqueVenda();
}
