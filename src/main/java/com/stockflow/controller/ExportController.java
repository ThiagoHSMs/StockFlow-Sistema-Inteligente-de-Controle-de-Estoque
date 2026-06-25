package com.stockflow.controller;

import com.stockflow.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exportação do catálogo de produtos em CSV e PDF. */
@Tag(name = "Exportação", description = "Exportação do catálogo de produtos em CSV e PDF")
@RestController
@RequestMapping("/produtos/exportar")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @Operation(summary = "Exportar produtos em formato CSV")
    @GetMapping("/csv")
    public ResponseEntity<byte[]> exportarCsv() {
        byte[] csv = exportService.exportarProdutosCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("produtos.csv").build().toString())
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @Operation(summary = "Exportar produtos em formato PDF")
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf() {
        byte[] pdf = exportService.exportarProdutosPdf();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("produtos.pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
