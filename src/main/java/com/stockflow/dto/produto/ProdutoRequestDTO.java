package com.stockflow.dto.produto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Dados de entrada para criação/atualização de um produto.
 * O campo {@code quantidadeAtual} representa o estoque inicial na criação;
 * alterações posteriores de quantidade devem ocorrer via movimentações.
 */
public record ProdutoRequestDTO(

        @NotBlank(message = "O código SKU é obrigatório")
        @Size(max = 50, message = "O código SKU deve ter no máximo 50 caracteres")
        String sku,

        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotBlank(message = "A categoria é obrigatória")
        @Size(max = 80, message = "A categoria deve ter no máximo 80 caracteres")
        String categoria,

        @NotNull(message = "O preço de compra é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "O preço de compra não pode ser negativo")
        BigDecimal precoCompra,

        @NotNull(message = "O preço de venda é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "O preço de venda não pode ser negativo")
        BigDecimal precoVenda,

        @NotNull(message = "A quantidade atual é obrigatória")
        @PositiveOrZero(message = "A quantidade atual não pode ser negativa")
        Integer quantidadeAtual,

        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        Integer estoqueMinimo
) {
}
