package com.ifce.eventif.dto;

import com.ifce.eventif.model.Categoria;
import com.ifce.eventif.model.Evento;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Set;

public record PaginaInicialDTO(
        Page<Evento> eventos,
        List<Categoria> categorias,
        Long categoriaId,
        Set<Long> inscritosIds
) {
}