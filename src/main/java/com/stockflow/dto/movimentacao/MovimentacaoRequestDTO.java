package com.stockflow.dto.movimentacao;

import com.stockflow.entity.enums.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dados de entrada para registrar uma movimentação de estoque.
 * O usuário responsável NÃO é informado pelo cliente: é resolvido a partir
 * do usuário autenticado (JWT), por questões de segurança e integridade da auditoria.
 */
public record MovimentacaoRequestDTO(

        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @NotNull(message = "O tipo de movimentação é obrigatório")
        TipoMovimentacao tipo,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String observacao
) {
}
