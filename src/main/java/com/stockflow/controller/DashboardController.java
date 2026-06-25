package com.stockflow.controller;

import com.stockflow.dto.dashboard.DashboardResponseDTO;
import com.stockflow.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de indicadores gerenciais do estoque. */
@Tag(name = "Dashboard", description = "Indicadores gerenciais do estoque")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Obter indicadores: total de produtos, estoque baixo, valor total do estoque e mais movimentados")
    @GetMapping
    public ResponseEntity<DashboardResponseDTO> obterDashboard() {
        return ResponseEntity.ok(dashboardService.gerar());
    }
}
