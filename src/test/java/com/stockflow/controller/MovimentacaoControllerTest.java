package com.stockflow.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.movimentacao.MovimentacaoRequestDTO;
import com.stockflow.dto.movimentacao.MovimentacaoResponseDTO;
import com.stockflow.entity.enums.TipoMovimentacao;
import com.stockflow.security.JwtService;
import com.stockflow.service.MovimentacaoService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MovimentacaoController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("MovimentacaoController")
class MovimentacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimentacaoService movimentacaoService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "operador1")
    @DisplayName("POST /movimentacoes deve retornar 201 ao registrar movimentação")
    void deveRegistrarMovimentacaoComSucesso() throws Exception {

        MovimentacaoRequestDTO dto =
                new MovimentacaoRequestDTO(
                        1L,
                        TipoMovimentacao.ENTRADA,
                        10,
                        "obs"
                );

        MovimentacaoResponseDTO response =
                new MovimentacaoResponseDTO(
                        1L,
                        1L,
                        "Parafuso Sextavado",
                        "SKU-001",
                        TipoMovimentacao.ENTRADA,
                        10,
                        60,
                        LocalDateTime.now(),
                        "operador1",
                        "obs"
                );

        when(movimentacaoService.registrar(
                any(MovimentacaoRequestDTO.class),
                eq("operador1")))
                .thenReturn(response);

        mockMvc.perform(post("/movimentacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo", is("ENTRADA")))
                .andExpect(jsonPath("$.saldoAposMovimentacao", is(60)));
    }

    @Test
    @WithMockUser(username = "operador1")
    @DisplayName("GET /movimentacoes deve retornar 200 com página de movimentações")
    void deveListarMovimentacoes() throws Exception {

        MovimentacaoResponseDTO response =
                new MovimentacaoResponseDTO(
                        1L,
                        1L,
                        "Parafuso Sextavado",
                        "SKU-001",
                        TipoMovimentacao.ENTRADA,
                        10,
                        60,
                        LocalDateTime.now(),
                        "operador1",
                        "obs"
                );

        Page<MovimentacaoResponseDTO> pagina =
                new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 10),
                        1
                );

        when(movimentacaoService.listar(any(), any(), any()))
                .thenReturn(pagina);

        mockMvc.perform(get("/movimentacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(1)));
    }
}