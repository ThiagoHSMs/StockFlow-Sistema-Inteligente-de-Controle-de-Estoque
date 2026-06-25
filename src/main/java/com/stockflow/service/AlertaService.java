package com.stockflow.service;

import com.stockflow.dto.alerta.AlertaEstoqueDTO;
import com.stockflow.entity.Produto;
import com.stockflow.repository.ProdutoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Responsável por identificar produtos cujo estoque atual está abaixo
 * (ou igual) ao estoque mínimo configurado, gerando os alertas de reposição.
 */
@Service
@RequiredArgsConstructor
public class AlertaService {

    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<AlertaEstoqueDTO> listarAlertasEstoqueBaixo() {
        return produtoRepository.findProdutosComEstoqueBaixo().stream()
                .map(this::toAlertaDTO)
                .toList();
    }

    private AlertaEstoqueDTO toAlertaDTO(Produto produto) {
        int faltante = produto.getEstoqueMinimo() - produto.getQuantidadeAtual();
        return new AlertaEstoqueDTO(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getCategoria(),
                produto.getQuantidadeAtual(),
                produto.getEstoqueMinimo(),
                Math.max(faltante, 0)
        );
    }
}
