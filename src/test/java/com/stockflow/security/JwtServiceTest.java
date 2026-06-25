package com.stockflow.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.stockflow.entity.Usuario;
import com.stockflow.entity.enums.Perfil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Testes unitários "puros" do JwtService — sem subir contexto Spring.
 * Os campos {@code @Value} (secret/expiration) são injetados via reflection,
 * já que fora do contexto Spring eles não são populados automaticamente.
 */
@DisplayName("JwtService")
class JwtServiceTest {

    private static final String TEST_SECRET =
            "dGVzdC1zZWNyZXQta2V5LWZvci1qdW5pdC10ZXN0cy1vbmx5LW5vdC1mb3ItcHJvZHVjdGlvbg==";

    private JwtService jwtService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);

        usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setNome("Administrador");
        usuario.setEmail("admin@stockflow.com");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);
    }

    @Test
    @DisplayName("Deve gerar um token JWT não vazio para um usuário válido")
    void deveGerarTokenValido() {
        String token = jwtService.generateToken(usuario);

        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
    }

    @Test
    @DisplayName("Deve extrair corretamente o username a partir do token gerado")
    void deveExtrairUsernameDoToken() {
        String token = jwtService.generateToken(usuario);

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("admin");
    }

    @Test
    @DisplayName("Token gerado deve ser considerado válido para o mesmo usuário")
    void tokenGeradoDeveSerValidoParaMesmoUsuario() {
        String token = jwtService.generateToken(usuario);

        assertThat(jwtService.isTokenValid(token, usuario)).isTrue();
    }

    @Test
    @DisplayName("Token gerado para um usuário não deve ser válido para outro usuário")
    void tokenNaoDeveSerValidoParaOutroUsuario() {
        String token = jwtService.generateToken(usuario);

        Usuario outroUsuario = new Usuario();
        outroUsuario.setUsername("operador1");
        outroUsuario.setPassword("hash");
        outroUsuario.setNome("Operador Um");
        outroUsuario.setEmail("operador1@stockflow.com");
        outroUsuario.setPerfil(Perfil.OPERADOR);
        outroUsuario.setAtivo(true);

        assertThat(jwtService.isTokenValid(token, outroUsuario)).isFalse();
    }

    @Test
    @DisplayName("Deve expor o tempo de expiração configurado")
    void deveExporTempoDeExpiracao() {
        assertThat(jwtService.getExpirationMs()).isEqualTo(3600000L);
    }
}
