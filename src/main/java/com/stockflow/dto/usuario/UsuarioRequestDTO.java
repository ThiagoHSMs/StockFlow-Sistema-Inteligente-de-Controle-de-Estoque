package com.stockflow.dto.usuario;

import com.stockflow.entity.enums.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados de entrada para criação de um usuário (operação restrita a ADMIN). */
public record UsuarioRequestDTO(

        @NotBlank(message = "O username é obrigatório")
        @Size(min = 3, max = 60, message = "O username deve ter entre 3 e 60 caracteres")
        String username,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String password,

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotNull(message = "O perfil é obrigatório")
        Perfil perfil
) {
}
