package com.stockflow.service;

import com.stockflow.dto.movimentacao.MovimentacaoRequestDTO;
import com.stockflow.dto.movimentacao.MovimentacaoResponseDTO;
import com.stockflow.entity.Movimentacao;
import com.stockflow.entity.Produto;
import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.TipoMovimentacao;
import com.stockflow.exception.EstoqueInsuficienteException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.mapper.MovimentacaoMapper;
import com.stockflow.repository.MovimentacaoRepository;
import com.stockflow.repository.ProdutoRepository;
import com.stockflow.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Centraliza as regras de negócio do controle de movimentações de estoque.
 *
 * <p>Regras aplicadas:</p>
 * <ul>
 *   <li><b>ENTRADA</b>: quantidadeAtual += quantidade</li>
 *   <li><b>SAIDA</b>: valida quantidade &lt;= quantidadeAtual, senão lança
 *       {@link EstoqueInsuficienteException}; em seguida quantidadeAtual -= quantidade</li>
 *   <li><b>AJUSTE</b>: define a quantidadeAtual diretamente para o valor informado,
 *       representando uma correção manual de inventário (ex.: balanço físico)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimentacaoMapper movimentacaoMapper;

    @Transactional
    public MovimentacaoResponseDTO registrar(MovimentacaoRequestDTO dto, String usernameResponsavel) {
        Produto produto = produtoRepository.findById(dto.produtoId())
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id: " + dto.produtoId()));

        Usuario usuario = usuarioRepository.findByUsername(usernameResponsavel)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usernameResponsavel));

        aplicarRegraDeEstoque(produto, dto.tipo(), dto.quantidade());
        produtoRepository.save(produto);

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setProduto(produto);
        movimentacao.setUsuario(usuario);
        movimentacao.setTipo(dto.tipo());
        movimentacao.setQuantidade(dto.quantidade());
        movimentacao.setObservacao(dto.observacao());

        movimentacao = movimentacaoRepository.save(movimentacao);

        log.info("Movimentação registrada: tipo={}, produtoId={}, quantidade={}, novoSaldo={}, usuario={}",
                dto.tipo(), produto.getId(), dto.quantidade(), produto.getQuantidadeAtual(), usernameResponsavel);

        return movimentacaoMapper.toResponseDTO(movimentacao, produto.getQuantidadeAtual());
    }

    private void aplicarRegraDeEstoque(Produto produto, TipoMovimentacao tipo, Integer quantidade) {
        switch (tipo) {
            case ENTRADA -> produto.setQuantidadeAtual(produto.getQuantidadeAtual() + quantidade);
            case SAIDA -> {
                if (quantidade > produto.getQuantidadeAtual()) {
                    throw new EstoqueInsuficienteException(produto.getNome(), produto.getQuantidadeAtual(), quantidade);
                }
                produto.setQuantidadeAtual(produto.getQuantidadeAtual() - quantidade);
            }
            case AJUSTE -> produto.setQuantidadeAtual(quantidade);
        }
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoResponseDTO> listar(Long produtoId, TipoMovimentacao tipo, Pageable pageable) {
        Page<Movimentacao> page = movimentacaoRepository.findAll((root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (produtoId != null) {
                predicates.add(cb.equal(root.get("produto").get("id"), produtoId));
            }
            if (tipo != null) {
                predicates.add(cb.equal(root.get("tipo"), tipo));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        }, pageable);

        return page.map(m -> movimentacaoMapper.toResponseDTO(m, m.getProduto().getQuantidadeAtual()));
    }
}
