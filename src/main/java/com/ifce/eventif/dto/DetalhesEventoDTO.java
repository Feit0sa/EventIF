package com.ifce.eventif.dto;

import com.ifce.eventif.model.Evento;
import java.util.Set;

public record DetalhesEventoDTO(
        Evento evento,
        boolean dono,
        Set<Long> atividadesInscritas,
        Set<Long> atividadesNaListaDeEspera,
        boolean eventoInscrito,
        boolean eventoCompleto
) {
}