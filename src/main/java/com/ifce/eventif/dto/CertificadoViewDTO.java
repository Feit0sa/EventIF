package com.ifce.eventif.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CertificadoViewDTO(
        String participante,
        String evento,
        String organizador,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        List<AtividadeCertificadoDTO> atividades,
        int cargaHorariaTotal
) {
}