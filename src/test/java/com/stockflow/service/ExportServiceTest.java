package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.stockflow.entity.Produto;
import com.stockflow.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExportService")
class ExportServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    private ExportService exportService;

    private Produto produto;

    @BeforeEach
    void setUp() {
        exportService = new ExportService(produtoRepository);

        produto = new Produto();
        produto.setId(1L);
        produto.setSku("SKU-001");
        produto.setNome("Parafuso Sextavado");
        produto.setCategoria("Ferragens");
        produto.setPrecoCompra(new BigDecimal("0.50"));
        produto.setPrecoVenda(new BigDecimal("1.20"));
        produto.setQuantidadeAtual(5);
        produto.setEstoqueMinimo(20);
    }

    @Test
    @DisplayName("Deve exportar produtos em CSV contendo o cabeçalho e os dados do produto")
    void deveExportarProdutosEmCsv() {
        when(produtoRepository.findAll()).thenReturn(List.of(produto));

        byte[] csv = exportService.exportarProdutosCsv();
        String conteudo = new String(csv, StandardCharsets.UTF_8);

        assertThat(conteudo).contains("SKU;Nome");
        assertThat(conteudo).contains("SKU-001");
        assertThat(conteudo).contains("SIM"); // estoque baixo (5 <= 20)
    }

    @Test
    @DisplayName("Deve exportar produtos em PDF gerando um arquivo não vazio")
    void deveExportarProdutosEmPdf() {
        when(produtoRepository.findAll()).thenReturn(List.of(produto));

        byte[] pdf = exportService.exportarProdutosPdf();

        assertThat(pdf).isNotEmpty();
        // Todo PDF válido começa com a assinatura "%PDF-"
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    @DisplayName("Deve exportar CSV vazio (apenas cabeçalho) quando não houver produtos")
    void deveExportarCsvVazioQuandoSemProdutos() {
        when(produtoRepository.findAll()).thenReturn(List.of());

        byte[] csv = exportService.exportarProdutosCsv();
        String conteudo = new String(csv, StandardCharsets.UTF_8);

        assertThat(conteudo).contains("SKU;Nome");
        assertThat(conteudo.split("\n")).hasSize(1);
    }
}
