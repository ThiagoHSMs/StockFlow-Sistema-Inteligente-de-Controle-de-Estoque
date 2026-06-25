package com.stockflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa um item do catálogo de produtos controlado pelo StockFlow.
 */
@Entity
@Table(name = "produtos", uniqueConstraints = @UniqueConstraint(name = "uk_produtos_sku", columnNames = "sku"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produto extends BaseEntity {

    @Column(name = "sku", nullable = false, length = 50)
    private String sku;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "descricao", length = 500)
    private String descricao;

    @Column(name = "categoria", nullable = false, length = 80)
    private String categoria;

    @Column(name = "preco_compra", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoCompra;

    @Column(name = "preco_venda", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoVenda;

    @Column(name = "quantidade_atual", nullable = false)
    private Integer quantidadeAtual;

    @Column(name = "estoque_minimo", nullable = false)
    private Integer estoqueMinimo;

    /**
     * Regra de negócio: produto está com estoque baixo quando a quantidade
     * atual é menor ou igual ao estoque mínimo definido.
     */
    @Transient
    public boolean isEstoqueBaixo() {
        return quantidadeAtual != null && estoqueMinimo != null && quantidadeAtual <= estoqueMinimo;
    }
}
