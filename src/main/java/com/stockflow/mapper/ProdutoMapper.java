package com.stockflow.mapper;

import com.stockflow.dto.produto.ProdutoRequestDTO;
import com.stockflow.dto.produto.ProdutoResponseDTO;
import com.stockflow.entity.Produto;
import org.springframework.stereotype.Component;

@Component
public class ProdutoMapper {

    public Produto toEntity(ProdutoRequestDTO dto) {
        Produto produto = new Produto();
        aplicar(dto, produto);
        return produto;
    }

    public void aplicar(ProdutoRequestDTO dto, Produto produto) {
        produto.setSku(dto.sku());
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setCategoria(dto.categoria());
        produto.setPrecoCompra(dto.precoCompra());
        produto.setPrecoVenda(dto.precoVenda());
        produto.setQuantidadeAtual(dto.quantidadeAtual());
        produto.setEstoqueMinimo(dto.estoqueMinimo());
    }

    public ProdutoResponseDTO toResponseDTO(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getCategoria(),
                produto.getPrecoCompra(),
                produto.getPrecoVenda(),
                produto.getQuantidadeAtual(),
                produto.getEstoqueMinimo(),
                produto.isEstoqueBaixo(),
                produto.getCriadoEm()
        );
    }
}
