package com.stockflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stockflow.dto.auth.LoginRequestDTO;
import com.stockflow.dto.auth.LoginResponseDTO;
import com.stockflow.dto.usuario.UsuarioRequestDTO;
import com.stockflow.dto.usuario.UsuarioResponseDTO;
import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.Perfil;
import com.stockflow.exception.UsuarioDuplicadoException;
import com.stockflow.mapper.UsuarioMapper;
import com.stockflow.repository.UsuarioRepository;
import com.stockflow.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        UsuarioMapper usuarioMapper = new UsuarioMapper(passwordEncoder);
        authService = new AuthService(authenticationManager, usuarioRepository, usuarioMapper, jwtService);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setNome("Administrador");
        usuario.setEmail("admin@stockflow.com");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);
    }

    @Test
    @DisplayName("Deve autenticar e retornar token JWT quando as credenciais forem válidas")
    void deveAutenticarERetornarToken() {
        when(authenticationManager.authenticate(any())).thenReturn(mock(Authentication.class));
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(usuario)).thenReturn("fake-jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        LoginResponseDTO response = authService.login(new LoginRequestDTO("admin", "admin123"));

        assertThat(response.token()).isEqualTo("fake-jwt-token");
        assertThat(response.username()).isEqualTo("admin");
        assertThat(response.perfil()).isEqualTo(Perfil.ADMIN);
        assertThat(response.expiraEmMs()).isEqualTo(86400000L);
    }

    @Test
    @DisplayName("Deve cadastrar um novo usuário com sucesso")
    void deveCadastrarUsuarioComSucesso() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO("operador1", "senha123", "Operador Um",
                "operador1@stockflow.com", Perfil.OPERADOR);

        when(usuarioRepository.existsByUsername("operador1")).thenReturn(false);
        when(usuarioRepository.existsByEmail("operador1@stockflow.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hash-fake");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponseDTO response = authService.registrar(dto);

        assertThat(response.username()).isEqualTo("operador1");
        assertThat(response.perfil()).isEqualTo(Perfil.OPERADOR);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar UsuarioDuplicadoException quando o username já existir")
    void deveLancarExcecaoQuandoUsernameDuplicado() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO("admin", "senha123", "Admin",
                "novo@stockflow.com", Perfil.ADMIN);

        when(usuarioRepository.existsByUsername("admin")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(dto))
                .isInstanceOf(UsuarioDuplicadoException.class)
                .hasMessageContaining("admin");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar UsuarioDuplicadoException quando o e-mail já existir")
    void deveLancarExcecaoQuandoEmailDuplicado() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO("novo", "senha123", "Novo Usuário",
                "admin@stockflow.com", Perfil.OPERADOR);

        when(usuarioRepository.existsByUsername("novo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("admin@stockflow.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(dto))
                .isInstanceOf(UsuarioDuplicadoException.class)
                .hasMessageContaining("admin@stockflow.com");

        verify(usuarioRepository, never()).save(any());
    }
}
