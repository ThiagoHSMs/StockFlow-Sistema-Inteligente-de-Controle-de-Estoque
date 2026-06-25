package com.stockflow.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.stockflow.dto.alerta.AlertaEstoqueDTO;
import com.stockflow.security.JwtService;
import com.stockflow.service.AlertaService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AlertaController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AlertaController")
class AlertaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AlertaService alertaService;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("GET /alertas deve retornar 200 com a lista de alertas")
    void deveRetornarListaDeAlertas() throws Exception {
        AlertaEstoqueDTO alerta = new AlertaEstoqueDTO(1L, "SKU-0005", "Disco de Corte", "Abrasivos", 5, 30, 25);

        when(alertaService.listarAlertasEstoqueBaixo()).thenReturn(List.of(alerta));

        mockMvc.perform(get("/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku", is("SKU-0005")))
                .andExpect(jsonPath("$[0].quantidadeFaltante", is(25)));
    }
}
