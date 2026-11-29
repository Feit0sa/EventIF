package com.ifce.eventif.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaFormDTO(
        @NotBlank(message = "Informe o nome da categoria.")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
        String nome
) {
        public static CategoriaFormDTO vazio() {
                return new CategoriaFormDTO(null);
        }
}
