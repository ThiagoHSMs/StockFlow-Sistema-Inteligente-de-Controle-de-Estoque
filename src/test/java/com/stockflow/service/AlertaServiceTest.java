package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.stockflow.dto.alerta.AlertaEstoqueDTO;
import com.stockflow.entity.Produto;
import com.stockflow.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertaService")
class AlertaServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    private AlertaService alertaService;

    @Test
    @DisplayName("Deve retornar alerta com a quantidade faltante calculada corretamente")
    void deveRetornarAlertaComQuantidadeFaltanteCorreta() {
        alertaService = new AlertaService(produtoRepository);

        Produto produto = new Produto();
        produto.setId(1L);
        produto.setSku("SKU-002");
        produto.setNome("Arruela Lisa");
        produto.setCategoria("Ferragens");
        produto.setPrecoCompra(new BigDecimal("0.10"));
        produto.setPrecoVenda(new BigDecimal("0.30"));
        produto.setQuantidadeAtual(5);
        produto.setEstoqueMinimo(20);

        when(produtoRepository.findProdutosComEstoqueBaixo()).thenReturn(List.of(produto));

        List<AlertaEstoqueDTO> alertas = alertaService.listarAlertasEstoqueBaixo();

        assertThat(alertas).hasSize(1);
        AlertaEstoqueDTO alerta = alertas.get(0);
        assertThat(alerta.sku()).isEqualTo("SKU-002");
        assertThat(alerta.quantidadeFaltante()).isEqualTo(15); // 20 - 5
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhum produto estiver com estoque baixo")
    void deveRetornarListaVaziaQuandoNenhumProdutoComEstoqueBaixo() {
        alertaService = new AlertaService(produtoRepository);
        when(produtoRepository.findProdutosComEstoqueBaixo()).thenReturn(List.of());

        List<AlertaEstoqueDTO> alertas = alertaService.listarAlertasEstoqueBaixo();

        assertThat(alertas).isEmpty();
    }
}
