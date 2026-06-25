package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.stockflow.dto.movimentacao.MovimentacaoRequestDTO;
import com.stockflow.dto.movimentacao.MovimentacaoResponseDTO;
import com.stockflow.entity.Produto;
import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.Perfil;
import com.stockflow.entity.enums.TipoMovimentacao;
import com.stockflow.exception.EstoqueInsuficienteException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.mapper.MovimentacaoMapper;
import com.stockflow.repository.MovimentacaoRepository;
import com.stockflow.repository.ProdutoRepository;
import com.stockflow.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimentacaoService - regras de negócio de estoque")
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepository movimentacaoRepository;
    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    private MovimentacaoService movimentacaoService;

    private Produto produto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        movimentacaoService = new MovimentacaoService(
                movimentacaoRepository, produtoRepository, usuarioRepository, new MovimentacaoMapper());

        produto = new Produto();
        produto.setId(1L);
        produto.setSku("SKU-001");
        produto.setNome("Parafuso Sextavado");
        produto.setCategoria("Ferragens");
        produto.setPrecoCompra(new BigDecimal("0.50"));
        produto.setPrecoVenda(new BigDecimal("1.20"));
        produto.setQuantidadeAtual(50);
        produto.setEstoqueMinimo(10);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("operador1");
        usuario.setNome("Operador Um");
        usuario.setEmail("operador1@stockflow.com");
        usuario.setPerfil(Perfil.OPERADOR);
        usuario.setAtivo(true);

        lenient().when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        lenient().when(usuarioRepository.findByUsername("operador1")).thenReturn(Optional.of(usuario));
        lenient().when(movimentacaoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("ENTRADA deve somar a quantidade ao estoque atual")
    void entradaDeveSomarQuantidadeAoEstoque() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(1L, TipoMovimentacao.ENTRADA, 30, "Compra de fornecedor");

        MovimentacaoResponseDTO response = movimentacaoService.registrar(dto, "operador1");

        assertThat(produto.getQuantidadeAtual()).isEqualTo(80); // 50 + 30
        assertThat(response.saldoAposMovimentacao()).isEqualTo(80);
        assertThat(response.tipo()).isEqualTo(TipoMovimentacao.ENTRADA);
    }

    @Test
    @DisplayName("SAIDA deve subtrair a quantidade do estoque quando houver saldo suficiente")
    void saidaDeveSubtrairQuantidadeDoEstoque() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(1L, TipoMovimentacao.SAIDA, 20, "Venda ao cliente");

        MovimentacaoResponseDTO response = movimentacaoService.registrar(dto, "operador1");

        assertThat(produto.getQuantidadeAtual()).isEqualTo(30); // 50 - 20
        assertThat(response.saldoAposMovimentacao()).isEqualTo(30);
    }

    @Test
    @DisplayName("SAIDA com quantidade maior que o estoque atual deve lançar EstoqueInsuficienteException")
    void saidaComQuantidadeMaiorQueEstoqueDeveLancarExcecao() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(1L, TipoMovimentacao.SAIDA, 100, "Tentativa inválida");

        assertThatThrownBy(() -> movimentacaoService.registrar(dto, "operador1"))
                .isInstanceOf(EstoqueInsuficienteException.class)
                .hasMessageContaining("Parafuso Sextavado");

        assertThat(produto.getQuantidadeAtual()).isEqualTo(50); // estoque não deve ser alterado
    }

    @Test
    @DisplayName("SAIDA com quantidade exatamente igual ao estoque atual deve ser permitida")
    void saidaComQuantidadeIgualAoEstoqueDevePermitir() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(1L, TipoMovimentacao.SAIDA, 50, "Zerar estoque");

        MovimentacaoResponseDTO response = movimentacaoService.registrar(dto, "operador1");

        assertThat(produto.getQuantidadeAtual()).isZero();
        assertThat(response.saldoAposMovimentacao()).isZero();
    }

    @Test
    @DisplayName("AJUSTE deve definir a quantidade atual diretamente para o valor informado")
    void ajusteDeveDefinirQuantidadeDiretamente() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(1L, TipoMovimentacao.AJUSTE, 15, "Balanço físico de inventário");

        MovimentacaoResponseDTO response = movimentacaoService.registrar(dto, "operador1");

        assertThat(produto.getQuantidadeAtual()).isEqualTo(15);
        assertThat(response.saldoAposMovimentacao()).isEqualTo(15);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o produto não existir")
    void deveLancarExcecaoQuandoProdutoNaoExiste() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(99L, TipoMovimentacao.ENTRADA, 10, null);

        assertThatThrownBy(() -> movimentacaoService.registrar(dto, "operador1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
