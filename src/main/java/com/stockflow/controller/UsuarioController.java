package com.stockflow.controller;

import com.stockflow.dto.usuario.UsuarioRequestDTO;
import com.stockflow.dto.usuario.UsuarioResponseDTO;
import com.stockflow.entity.Usuario;
import com.stockflow.mapper.UsuarioMapper;
import com.stockflow.repository.UsuarioRepository;
import com.stockflow.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gestão de usuários do sistema (perfis ADMIN e OPERADOR). Acesso restrito ao ADMIN. */
@Tag(name = "Usuários", description = "Gestão de usuários do sistema (restrito a ADMIN)")
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    @Operation(summary = "Cadastrar um novo usuário (ADMIN ou OPERADOR)")
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO criado = authService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @Operation(summary = "Listar usuários cadastrados")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return ResponseEntity.ok(usuarios.stream().map(usuarioMapper::toResponseDTO).toList());
    }
}
