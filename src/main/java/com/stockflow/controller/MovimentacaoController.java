package com.stockflow.controller;

import com.stockflow.dto.movimentacao.MovimentacaoRequestDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.stockflow.dto.movimentacao.MovimentacaoResponseDTO;
import com.stockflow.entity.enums.TipoMovimentacao;
import com.stockflow.service.MovimentacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Movimentações",
        description = "Registro e consulta de entradas, saídas e ajustes de estoque"
)
@RestController
@RequestMapping("/movimentacoes")
@RequiredArgsConstructor
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    @Operation(summary = "Registrar uma movimentação de estoque (entrada, saída ou ajuste)")
    @PostMapping
    public ResponseEntity<MovimentacaoResponseDTO> registrar(
            @Valid @RequestBody MovimentacaoRequestDTO dto) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new IllegalStateException("Usuário não autenticado");
        }

        MovimentacaoResponseDTO registrada =
                movimentacaoService.registrar(dto, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(registrada);
    }

    @Operation(summary = "Listar movimentações com paginação e filtros por produto e tipo")
    @GetMapping
    public ResponseEntity<Page<MovimentacaoResponseDTO>> listar(
            @RequestParam(required = false) Long produtoId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            Pageable pageable) {

        return ResponseEntity.ok(
                movimentacaoService.listar(produtoId, tipo, pageable)
        );
    }
}