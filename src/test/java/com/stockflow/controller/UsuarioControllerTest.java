package com.stockflow.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.usuario.UsuarioRequestDTO;
import com.stockflow.dto.usuario.UsuarioResponseDTO;
import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.Perfil;
import com.stockflow.mapper.UsuarioMapper;
import com.stockflow.repository.UsuarioRepository;
import com.stockflow.security.JwtService;
import com.stockflow.service.AuthService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("UsuarioController")
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;
    @MockBean
    private UsuarioRepository usuarioRepository;
    @MockBean
    private UsuarioMapper usuarioMapper;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("POST /usuarios deve retornar 201 ao cadastrar usuário")
    void deveCriarUsuarioComSucesso() throws Exception {
        UsuarioRequestDTO request = new UsuarioRequestDTO("operador1", "senha123", "Operador Um",
                "operador1@stockflow.com", Perfil.OPERADOR);
        UsuarioResponseDTO response = new UsuarioResponseDTO(1L, "operador1", "Operador Um",
                "operador1@stockflow.com", Perfil.OPERADOR, true);

        when(authService.registrar(any(UsuarioRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username", is("operador1")));
    }

    @Test
    @DisplayName("GET /usuarios deve retornar 200 com a lista de usuários")
    void deveListarUsuarios() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setNome("Administrador");
        usuario.setEmail("admin@stockflow.com");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);

        UsuarioResponseDTO response = new UsuarioResponseDTO(1L, "admin", "Administrador",
                "admin@stockflow.com", Perfil.ADMIN, true);

        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));
        when(usuarioMapper.toResponseDTO(usuario)).thenReturn(response);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username", is("admin")));
    }
}
