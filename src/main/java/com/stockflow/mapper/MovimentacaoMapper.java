package com.stockflow.mapper;

import com.stockflow.dto.movimentacao.MovimentacaoResponseDTO;
import com.stockflow.entity.Movimentacao;
import org.springframework.stereotype.Component;

@Component
public class MovimentacaoMapper {

    public MovimentacaoResponseDTO toResponseDTO(Movimentacao movimentacao, Integer saldoAposMovimentacao) {
        return new MovimentacaoResponseDTO(
                movimentacao.getId(),
                movimentacao.getProduto().getId(),
                movimentacao.getProduto().getNome(),
                movimentacao.getProduto().getSku(),
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                saldoAposMovimentacao,
                movimentacao.getData(),
                movimentacao.getUsuario().getUsername(),
                movimentacao.getObservacao()
        );
    }
}
