package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.stockflow.dto.dashboard.DashboardResponseDTO;
import com.stockflow.repository.MovimentacaoRepository;
import com.stockflow.repository.ProdutoRepository;
import com.stockflow.repository.projection.ProdutoMaisMovimentadoProjection;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardService")
class DashboardServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardService(produtoRepository, movimentacaoRepository);
    }

    @Test
    @DisplayName("Deve agregar corretamente os indicadores do dashboard")
    void deveAgregarIndicadoresCorretamente() {
        when(produtoRepository.count()).thenReturn(25L);
        when(produtoRepository.countProdutosComEstoqueBaixo()).thenReturn(4L);
        when(produtoRepository.calcularValorTotalEstoqueCusto()).thenReturn(new BigDecimal("1500.00"));
        when(produtoRepository.calcularValorTotalEstoqueVenda()).thenReturn(new BigDecimal("3200.00"));

        ProdutoMaisMovimentadoProjection projecao = mock(ProdutoMaisMovimentadoProjection.class);
        when(projecao.getProdutoId()).thenReturn(1L);
        when(projecao.getSku()).thenReturn("SKU-0001");
        when(projecao.getNome()).thenReturn("Parafuso Sextavado");
        when(projecao.getTotal()).thenReturn(120L);

        when(movimentacaoRepository.findProdutosMaisMovimentados(any())).thenReturn(List.of(projecao));

        DashboardResponseDTO dashboard = dashboardService.gerar();

        assertThat(dashboard.totalProdutos()).isEqualTo(25L);
        assertThat(dashboard.totalProdutosEstoqueBaixo()).isEqualTo(4L);
        assertThat(dashboard.valorTotalEstoqueCusto()).isEqualByComparingTo("1500.00");
        assertThat(dashboard.valorTotalEstoqueVenda()).isEqualByComparingTo("3200.00");
        assertThat(dashboard.produtosMaisMovimentados()).hasSize(1);
        assertThat(dashboard.produtosMaisMovimentados().get(0).sku()).isEqualTo("SKU-0001");
        assertThat(dashboard.produtosMaisMovimentados().get(0).totalMovimentado()).isEqualTo(120L);
    }

    @Test
    @DisplayName("Deve retornar lista vazia de produtos mais movimentados quando não houver movimentações")
    void deveRetornarListaVaziaQuandoSemMovimentacoes() {
        when(produtoRepository.count()).thenReturn(0L);
        when(produtoRepository.countProdutosComEstoqueBaixo()).thenReturn(0L);
        when(produtoRepository.calcularValorTotalEstoqueCusto()).thenReturn(BigDecimal.ZERO);
        when(produtoRepository.calcularValorTotalEstoqueVenda()).thenReturn(BigDecimal.ZERO);
        when(movimentacaoRepository.findProdutosMaisMovimentados(any())).thenReturn(List.of());

        DashboardResponseDTO dashboard = dashboardService.gerar();

        assertThat(dashboard.produtosMaisMovimentados()).isEmpty();
    }
}
