package com.ifce.eventif.service;

import com.ifce.eventif.dto.DetalhesEventoDTO;
import com.ifce.eventif.dto.PaginaInicialDTO;
import com.ifce.eventif.model.Evento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class EventoConsultaService {

    private final EventoService eventoService;
    private final CategoriaService categoriaService;
    private final InscricaoService inscricaoService;

    public EventoConsultaService(EventoService eventoService,
                                 CategoriaService categoriaService,
                                 InscricaoService inscricaoService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
        this.inscricaoService = inscricaoService;
    }

    @Transactional(readOnly = true)
    public PaginaInicialDTO paginaInicial(Long categoriaId, int pagina, String email) {
        Set<Long> inscritos = email == null
                ? Set.of()
                : inscricaoService.eventosTotalmenteInscritos(email);
        return new PaginaInicialDTO(
                eventoService.listarPublicados(categoriaId, pagina),
                categoriaService.listar(),
                categoriaId, inscritos);
    }

    @Transactional(readOnly = true)
    public DetalhesEventoDTO detalhar(Long eventoId, String email) {
        Evento evento = eventoService.buscarParaVisualizar(eventoId, email);
        boolean dono = email != null && evento.getOrganizador().getEmail().equals(email);
        Set<Long> inscritas = email == null
                ? Set.of()
                : inscricaoService.atividadesInscritas(email, eventoId);
        Set<Long> naListaDeEspera = email == null
                ? Set.of()
                : inscricaoService.atividadesNaListaDeEspera(email, eventoId);
        boolean inscritoEmTodas = !inscritas.isEmpty()
                && inscritas.size() >= evento.getAtividades().size();
        Set<Long> atividadesProcessadas = new HashSet<>(inscritas);
        atividadesProcessadas.addAll(naListaDeEspera);
        boolean eventoCompleto = !evento.getAtividades().isEmpty() && atividadesProcessadas.size() >= evento.getAtividades().size();
        return new DetalhesEventoDTO(evento, dono, inscritas, naListaDeEspera, inscritoEmTodas, eventoCompleto);
    }
}