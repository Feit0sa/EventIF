package com.ifce.eventif.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroFormDTO(
    @NotBlank(message = "Informe o seu nome.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    String nome,

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "E-mail inválido.")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Informe a senha.")
    @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres.")
    String senha
) {
    public static CadastroFormDTO vazio() {
        return new CadastroFormDTO(null, null, null);
    }
}
