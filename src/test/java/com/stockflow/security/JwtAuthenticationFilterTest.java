package com.stockflow.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.Perfil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtAuthenticationFilter")
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private UserDetailsService userDetailsService;

    private JwtAuthenticationFilter filter;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(jwtService, userDetailsService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        filterChain = mock(FilterChain.class);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Deve seguir a cadeia de filtros sem autenticar quando não há header Authorization")
    void deveSeguirCadeiaSemAutenticarQuandoSemHeader() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Deve autenticar o usuário quando o token JWT for válido")
    void deveAutenticarQuandoTokenValido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setNome("Administrador");
        usuario.setEmail("admin@stockflow.com");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);

        when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
        when(jwtService.extractUsername("token-valido")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(usuario);
        when(jwtService.isTokenValid("token-valido", usuario)).thenReturn(true);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Não deve autenticar quando o token for inválido")
    void naoDeveAutenticarQuandoTokenInvalido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setNome("Administrador");
        usuario.setEmail("admin@stockflow.com");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);

        when(request.getHeader("Authorization")).thenReturn("Bearer token-expirado");
        when(jwtService.extractUsername("token-expirado")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(usuario);
        when(jwtService.isTokenValid("token-expirado", usuario)).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Deve seguir a cadeia de filtros mesmo quando a validação do token lança exceção")
    void deveSeguirCadeiaQuandoTokenLancaExcecao() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer token-malformado");
        when(jwtService.extractUsername("token-malformado")).thenThrow(new RuntimeException("token inválido"));

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(userDetailsService, never()).loadUserByUsername(anyString());
    }
}
