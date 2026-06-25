package com.stockflow.dto.movimentacao;

import com.stockflow.entity.enums.TipoMovimentacao;
import java.time.LocalDateTime;

public record MovimentacaoResponseDTO(
        Long id,
        Long produtoId,
        String produtoNome,
        String produtoSku,
        TipoMovimentacao tipo,
        Integer quantidade,
        Integer saldoAposMovimentacao,
        LocalDateTime data,
        String usuarioResponsavel,
        String observacao
) {
}
