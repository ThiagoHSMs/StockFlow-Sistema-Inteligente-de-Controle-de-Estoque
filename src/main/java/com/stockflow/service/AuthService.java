package com.stockflow.service;

import com.stockflow.dto.auth.LoginRequestDTO;
import com.stockflow.dto.auth.LoginResponseDTO;
import com.stockflow.dto.usuario.UsuarioRequestDTO;
import com.stockflow.dto.usuario.UsuarioResponseDTO;
import com.stockflow.entity.Usuario;
import com.stockflow.exception.UsuarioDuplicadoException;
import com.stockflow.mapper.UsuarioMapper;
import com.stockflow.repository.UsuarioRepository;
import com.stockflow.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Autenticação (login) e cadastro de usuários do sistema.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDTO dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password()));

        Usuario usuario = usuarioRepository.findByUsername(dto.username())
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado"));

        String token = jwtService.generateToken(usuario);
        log.info("Login efetuado: username={}, perfil={}", usuario.getUsername(), usuario.getPerfil());

        return new LoginResponseDTO(token, usuario.getUsername(), usuario.getPerfil(), jwtService.getExpirationMs());
    }

    @Transactional
    public UsuarioResponseDTO registrar(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByUsername(dto.username())) {
            throw new UsuarioDuplicadoException("Já existe um usuário com o username '" + dto.username() + "'");
        }
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new UsuarioDuplicadoException("Já existe um usuário com o e-mail '" + dto.email() + "'");
        }

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario = usuarioRepository.save(usuario);
        log.info("Usuário cadastrado: username={}, perfil={}", usuario.getUsername(), usuario.getPerfil());

        return usuarioMapper.toResponseDTO(usuario);
    }
}
