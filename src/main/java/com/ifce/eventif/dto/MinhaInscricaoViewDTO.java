package com.ifce.eventif.dto;

import com.ifce.eventif.model.Evento;

import java.util.List;

public record MinhaInscricaoViewDTO(
        Evento evento,
        String statusTexto,
        String acao,
        List<AtividadeViewDTO> atividades
) {
}
