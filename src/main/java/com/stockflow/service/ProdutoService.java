package com.stockflow.service;

import com.stockflow.dto.produto.ProdutoRequestDTO;
import com.stockflow.dto.produto.ProdutoResponseDTO;
import com.stockflow.entity.Produto;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.exception.SkuDuplicadoException;
import com.stockflow.mapper.ProdutoMapper;
import com.stockflow.repository.ProdutoRepository;
import com.stockflow.repository.specification.ProdutoSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio relacionadas ao cadastro e consulta de produtos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final ProdutoMapper produtoMapper;

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        if (produtoRepository.existsBySkuIgnoreCase(dto.sku())) {
            throw new SkuDuplicadoException(dto.sku());
        }
        Produto produto = produtoMapper.toEntity(dto);
        produto = produtoRepository.save(produto);
        log.info("Produto criado: id={}, sku={}", produto.getId(), produto.getSku());
        return produtoMapper.toResponseDTO(produto);
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = buscarEntidadePorId(id);

        if (produtoRepository.existsBySkuIgnoreCaseAndIdNot(dto.sku(), id)) {
            throw new SkuDuplicadoException(dto.sku());
        }

        produtoMapper.aplicar(dto, produto);
        produto = produtoRepository.save(produto);
        log.info("Produto atualizado: id={}, sku={}", produto.getId(), produto.getSku());
        return produtoMapper.toResponseDTO(produto);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarEntidadePorId(id);
        produtoRepository.delete(produto);
        log.info("Produto excluído: id={}, sku={}", id, produto.getSku());
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        return produtoMapper.toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(String nome, String sku, String categoria, Pageable pageable) {
        return produtoRepository.findAll(ProdutoSpecification.comFiltros(nome, sku, categoria), pageable)
                .map(produtoMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public Produto buscarEntidadePorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id: " + id));
    }
}
