package com.ifce.eventif.dto;

import com.ifce.eventif.model.Atividade;
import com.ifce.eventif.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public record AtividadeFormDTO(
    @NotBlank(message = "Informe o título da atividade.")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.")
    String titulo,

    @NotNull(message = "Selecione o tipo da atividade.")
    TipoAtividade tipo,

    @NotBlank(message = "Informe o ministrante.")
    @Size(max = 120, message = "O ministrante deve ter no máximo 120 caracteres.")
    String ministrante,

    @NotNull(message = "Informe a data e o horário de início.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime inicio,

    @NotNull(message = "Informe a data e o horário de término.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime fim,

    @NotNull(message = "Informe a carga horária.")
    @Positive(message = "A carga horária deve ser maior que zero.")
    Integer cargaHoraria,

    @NotNull(message = "Informe a quantidade de vagas.")
    @Positive(message = "As vagas devem ser maiores que zero.")
    Integer vagas
) {
    public AtividadeFormDTO(Atividade a) {
        this(
                a.getTitulo(),
                a.getTipo(),
                a.getMinistrante(),
                a.getInicio(),
                a.getFim(),
                a.getCargaHoraria(),
                a.getVagas()
        );
    }

    public static AtividadeFormDTO vazio() {
        return new AtividadeFormDTO(null, null, null, null, null, null, null);
    }
}
