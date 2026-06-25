package com.stockflow.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.produto.ProdutoRequestDTO;
import com.stockflow.dto.produto.ProdutoResponseDTO;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.exception.SkuDuplicadoException;
import com.stockflow.security.JwtService;
import com.stockflow.service.ProdutoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes da camada web (controller + validação + serialização JSON) do {@link ProdutoController}.
 * O filtro de segurança é desabilitado neste slice ({@code addFilters = false}) porque o foco
 * aqui é o contrato HTTP/JSON do endpoint; as regras de autorização (RBAC) são cobertas
 * separadamente pela configuração de {@link com.stockflow.security.SecurityConfig}.
 *
 * <p>{@code JwtService} e {@code UserDetailsService} são mockados porque o {@code @WebMvcTest}
 * inclui automaticamente qualquer bean do tipo {@code Filter} no contexto (incluindo o
 * {@code JwtAuthenticationFilter}), mesmo com {@code addFilters = false}; sem esses mocks,
 * o construtor do filtro não consegue ser satisfeito e o contexto falha ao subir.</p>
 */
@WebMvcTest(ProdutoController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ProdutoController")
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProdutoService produtoService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    private ProdutoRequestDTO requestValido() {
        return new ProdutoRequestDTO("SKU-001", "Parafuso Sextavado", "Parafuso M8", "Ferragens",
                new BigDecimal("0.50"), new BigDecimal("1.20"), 100, 20);
    }

    private ProdutoResponseDTO responsePadrao() {
        return new ProdutoResponseDTO(1L, "SKU-001", "Parafuso Sextavado", "Parafuso M8", "Ferragens",
                new BigDecimal("0.50"), new BigDecimal("1.20"), 100, 20, false, LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /produtos deve retornar 201 ao criar produto com dados válidos")
    void deveRetornar201AoCriarProdutoValido() throws Exception {
        when(produtoService.criar(any(ProdutoRequestDTO.class))).thenReturn(responsePadrao());

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku", is("SKU-001")))
                .andExpect(jsonPath("$.estoqueBaixo", is(false)));
    }

    @Test
    @DisplayName("POST /produtos deve retornar 400 quando o nome estiver em branco")
    void deveRetornar400QuandoNomeEmBranco() throws Exception {
        ProdutoRequestDTO invalido = new ProdutoRequestDTO("SKU-001", "", "Desc", "Ferragens",
                new BigDecimal("0.50"), new BigDecimal("1.20"), 100, 20);

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.nome").exists());
    }

    @Test
    @DisplayName("POST /produtos deve retornar 409 quando o SKU já existir")
    void deveRetornar409QuandoSkuDuplicado() throws Exception {
        when(produtoService.criar(any(ProdutoRequestDTO.class))).thenThrow(new SkuDuplicadoException("SKU-001"));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /produtos/{id} deve retornar 200 com o produto encontrado")
    void deveRetornar200AoBuscarProdutoExistente() throws Exception {
        when(produtoService.buscarPorId(1L)).thenReturn(responsePadrao());

        mockMvc.perform(get("/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Parafuso Sextavado")));
    }

    @Test
    @DisplayName("GET /produtos/{id} deve retornar 404 quando o produto não existir")
    void deveRetornar404QuandoProdutoNaoExiste() throws Exception {
        when(produtoService.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Produto não encontrado com id: 99"));

        mockMvc.perform(get("/produtos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /produtos deve retornar 200 com página de produtos")
    void deveRetornar200AoListarProdutos() throws Exception {
        Page<ProdutoResponseDTO> pagina = new PageImpl<>(java.util.List.of(responsePadrao()), PageRequest.of(0, 10), 1);
        when(produtoService.listar(any(), any(), any(), any())).thenReturn(pagina);

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].sku", is("SKU-001")))
                .andExpect(jsonPath("$.totalElements", is(1)));
    }

    @Test
    @DisplayName("DELETE /produtos/{id} deve retornar 204 ao excluir produto existente")
    void deveRetornar204AoExcluirProduto() throws Exception {
        doNothing().when(produtoService).excluir(1L);

        mockMvc.perform(delete("/produtos/1"))
                .andExpect(status().isNoContent());
    }
}
