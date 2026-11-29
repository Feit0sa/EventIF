package com.ifce.eventif.dto;

import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.Usuario;

import java.util.List;

public record PerfilDTO(
        Usuario usuario,
        List<MinhaInscricaoViewDTO> inscricoes,
        List<Evento> meusEventos
) {
}