package com.stockflow.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.stockflow.entity.Produto;
import com.stockflow.repository.ProdutoRepository;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Geração dos relatórios de exportação do catálogo de produtos em CSV e PDF.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public byte[] exportarProdutosCsv() {
        List<Produto> produtos = produtoRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID;SKU;Nome;Categoria;Preco Compra;Preco Venda;Quantidade Atual;Estoque Minimo;Estoque Baixo;Data Cadastro\n");

        for (Produto p : produtos) {
            sb.append(p.getId()).append(';')
                    .append(p.getSku()).append(';')
                    .append(p.getNome()).append(';')
                    .append(p.getCategoria()).append(';')
                    .append(p.getPrecoCompra()).append(';')
                    .append(p.getPrecoVenda()).append(';')
                    .append(p.getQuantidadeAtual()).append(';')
                    .append(p.getEstoqueMinimo()).append(';')
                    .append(p.isEstoqueBaixo() ? "SIM" : "NAO").append(';')
                    .append(p.getCriadoEm() != null ? p.getCriadoEm().format(FORMATTER) : "")
                    .append('\n');
        }

        log.info("Exportação CSV gerada com {} produtos", produtos.size());
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] exportarProdutosPdf() {
        List<Produto> produtos = produtoRepository.findAll();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(document, out);
            document.open();

            Font tituloFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph titulo = new Paragraph("StockFlow - Relatório de Produtos", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);

            for (String header : new String[]{"SKU", "Nome", "Categoria", "Preço Compra", "Preço Venda",
                    "Qtd. Atual", "Estoque Mín.", "Status"}) {
                PdfPCell cell = new PdfPCell(new Paragraph(header, headerFont));
                table.addCell(cell);
            }

            for (Produto p : produtos) {
                table.addCell(p.getSku());
                table.addCell(p.getNome());
                table.addCell(p.getCategoria());
                table.addCell("R$ " + p.getPrecoCompra());
                table.addCell("R$ " + p.getPrecoVenda());
                table.addCell(String.valueOf(p.getQuantidadeAtual()));
                table.addCell(String.valueOf(p.getEstoqueMinimo()));
                table.addCell(p.isEstoqueBaixo() ? "ESTOQUE BAIXO" : "OK");
            }

            document.add(table);
            document.close();

            log.info("Exportação PDF gerada com {} produtos", produtos.size());
            return out.toByteArray();
        } catch (DocumentException | IOException ex) {
            log.error("Falha ao gerar PDF de produtos", ex);
            throw new IllegalStateException("Não foi possível gerar o relatório em PDF", ex);
        }
    }
}
