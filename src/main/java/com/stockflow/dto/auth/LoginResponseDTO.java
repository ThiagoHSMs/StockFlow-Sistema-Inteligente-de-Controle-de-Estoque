package com.stockflow.dto.auth;

import com.stockflow.entity.enums.Perfil;

public record LoginResponseDTO(
        String token,
        String tipo,
        String username,
        Perfil perfil,
        long expiraEmMs
) {
    public LoginResponseDTO(String token, String username, Perfil perfil, long expiraEmMs) {
        this(token, "Bearer", username, perfil, expiraEmMs);
    }
}
