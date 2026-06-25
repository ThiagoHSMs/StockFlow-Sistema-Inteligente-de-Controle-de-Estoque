package com.stockflow.controller;

import com.stockflow.dto.alerta.AlertaEstoqueDTO;
import com.stockflow.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de consulta de alertas de produtos com estoque abaixo do mínimo. */
@Tag(name = "Alertas", description = "Consulta de produtos com estoque abaixo do mínimo")
@RestController
@RequestMapping("/alertas")
@RequiredArgsConstructor
public class AlertaController {

    private final AlertaService alertaService;

    @Operation(summary = "Listar produtos com estoque abaixo do mínimo configurado")
    @GetMapping
    public ResponseEntity<List<AlertaEstoqueDTO>> listarAlertas() {
        return ResponseEntity.ok(alertaService.listarAlertasEstoqueBaixo());
    }
}
