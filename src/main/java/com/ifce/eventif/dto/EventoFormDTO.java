package com.ifce.eventif.dto;

import com.ifce.eventif.model.Evento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public record EventoFormDTO(
    @NotBlank(message = "Informe o nome do evento.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    String titulo,

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
    String descricao,

    @NotBlank(message = "Informe o local.")
    @Size(max = 150, message = "O local deve ter no máximo 150 caracteres.")
    String local,

    @NotNull(message = "Selecione uma categoria.")
    Long categoriaId,

    @NotNull(message = "Informe a data e o horário de início.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime dataInicio,

    @NotNull(message = "Informe a data e o horário de término.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime dataFim
) {
    public EventoFormDTO(Evento e) {
        this(
                e.getTitulo(),
                e.getDescricao(),
                e.getLocal(),
                e.getCategoria().getId(),
                e.getDataInicio(),
                e.getDataFim()
        );
    }

    public static EventoFormDTO vazio() {
        return new EventoFormDTO(null, null, null, null, null, null);
    }
}
