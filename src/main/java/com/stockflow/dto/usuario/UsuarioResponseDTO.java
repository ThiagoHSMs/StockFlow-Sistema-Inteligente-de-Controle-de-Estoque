package com.stockflow.dto.usuario;

import com.stockflow.entity.enums.Perfil;

public record UsuarioResponseDTO(
        Long id,
        String username,
        String nome,
        String email,
        Perfil perfil,
        boolean ativo
) {
}
