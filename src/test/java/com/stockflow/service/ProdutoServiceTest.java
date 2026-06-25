package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stockflow.dto.produto.ProdutoRequestDTO;
import com.stockflow.dto.produto.ProdutoResponseDTO;
import com.stockflow.entity.Produto;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.exception.SkuDuplicadoException;
import com.stockflow.mapper.ProdutoMapper;
import com.stockflow.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProdutoService")
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    private ProdutoService produtoService;

    private final ProdutoMapper produtoMapper = new ProdutoMapper();

    private ProdutoRequestDTO requestDTO;
    private Produto produto;

    @BeforeEach
    void setUp() {
        produtoService = new ProdutoService(produtoRepository, produtoMapper);

        requestDTO = new ProdutoRequestDTO(
                "SKU-001", "Parafuso Sextavado", "Parafuso M8", "Ferragens",
                new BigDecimal("0.50"), new BigDecimal("1.20"), 100, 20);

        produto = new Produto();
        produto.setId(1L);
        produto.setSku("SKU-001");
        produto.setNome("Parafuso Sextavado");
        produto.setDescricao("Parafuso M8");
        produto.setCategoria("Ferragens");
        produto.setPrecoCompra(new BigDecimal("0.50"));
        produto.setPrecoVenda(new BigDecimal("1.20"));
        produto.setQuantidadeAtual(100);
        produto.setEstoqueMinimo(20);
    }

    @Test
    @DisplayName("Deve criar um produto com sucesso quando o SKU não existir")
    void deveCriarProdutoComSucesso() {
        when(produtoRepository.existsBySkuIgnoreCase("SKU-001")).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);

        ProdutoResponseDTO response = produtoService.criar(requestDTO);

        assertThat(response).isNotNull();
        assertThat(response.sku()).isEqualTo("SKU-001");
        assertThat(response.estoqueBaixo()).isFalse();
        verify(produtoRepository, times(1)).save(any(Produto.class));
    }

    @Test
    @DisplayName("Deve lançar SkuDuplicadoException ao criar produto com SKU já existente")
    void deveLancarExcecaoAoCriarProdutoComSkuDuplicado() {
        when(produtoRepository.existsBySkuIgnoreCase("SKU-001")).thenReturn(true);

        assertThatThrownBy(() -> produtoService.criar(requestDTO))
                .isInstanceOf(SkuDuplicadoException.class)
                .hasMessageContaining("SKU-001");

        verify(produtoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao buscar produto inexistente")
    void deveLancarExcecaoAoBuscarProdutoInexistente() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Deve identificar corretamente produto com estoque baixo")
    void deveIdentificarProdutoComEstoqueBaixo() {
        produto.setQuantidadeAtual(10);
        produto.setEstoqueMinimo(20);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        ProdutoResponseDTO response = produtoService.buscarPorId(1L);

        assertThat(response.estoqueBaixo()).isTrue();
    }

    @Test
    @DisplayName("Deve excluir produto existente com sucesso")
    void deveExcluirProdutoComSucesso() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        produtoService.excluir(1L);

        verify(produtoRepository, times(1)).delete(produto);
    }

    @Test
    @DisplayName("Deve lançar SkuDuplicadoException ao atualizar produto para SKU de outro produto")
    void deveLancarExcecaoAoAtualizarComSkuDeOutroProduto() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.existsBySkuIgnoreCaseAndIdNot("SKU-001", 1L)).thenReturn(true);

        assertThatThrownBy(() -> produtoService.atualizar(1L, requestDTO))
                .isInstanceOf(SkuDuplicadoException.class);
    }

    @Test
    @DisplayName("Deve listar produtos paginados aplicando os filtros informados")
    @SuppressWarnings("unchecked")
    void deveListarProdutosComFiltros() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Produto> paginaEntidades = new PageImpl<>(List.of(produto), pageable, 1);

        when(produtoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(paginaEntidades);

        Page<ProdutoResponseDTO> resultado = produtoService.listar("Parafuso", null, "Ferragens", pageable);

        assertThat(resultado.getTotalElements()).isEqualTo(1);
        assertThat(resultado.getContent().get(0).sku()).isEqualTo("SKU-001");
    }
}
