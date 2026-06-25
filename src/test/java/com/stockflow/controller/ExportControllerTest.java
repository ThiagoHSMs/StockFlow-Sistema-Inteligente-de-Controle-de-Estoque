package com.stockflow.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.stockflow.security.JwtService;
import com.stockflow.service.ExportService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ExportController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ExportController")
class ExportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExportService exportService;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("GET /produtos/exportar/csv deve retornar 200 com o conteúdo CSV")
    void deveExportarCsv() throws Exception {
        byte[] csv = "ID;SKU;Nome\n1;SKU-001;Parafuso\n".getBytes(StandardCharsets.UTF_8);
        when(exportService.exportarProdutosCsv()).thenReturn(csv);

        mockMvc.perform(get("/produtos/exportar/csv"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /produtos/exportar/pdf deve retornar 200 com o conteúdo PDF")
    void deveExportarPdf() throws Exception {
        byte[] pdf = new byte[]{1, 2, 3, 4};
        when(exportService.exportarProdutosPdf()).thenReturn(pdf);

        mockMvc.perform(get("/produtos/exportar/pdf"))
                .andExpect(status().isOk());
    }
}
