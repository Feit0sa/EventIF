package com.ifce.eventif.service;

import com.ifce.eventif.dto.MinhaInscricaoViewDTO;
import com.ifce.eventif.dto.PerfilDTO;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilService {

    private final UsuarioService usuarioService;
    private final InscricaoService inscricaoService;
    private final EventoService eventoService;

    public PerfilService(UsuarioService usuarioService,
                         InscricaoService inscricaoService,
                         EventoService eventoService) {
        this.usuarioService = usuarioService;
        this.inscricaoService = inscricaoService;
        this.eventoService = eventoService;
    }

    @Transactional(readOnly = true)
    public PerfilDTO carregar(String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        List<MinhaInscricaoViewDTO> inscricoes = usuario.isParticipante()
                ? inscricaoService.listarMinhasInscricoes(email)
                : List.of();
        List<Evento> meusEventos = usuario.isOrganizador()
                ? eventoService.listarDoOrganizador(email)
                : List.of();
        return new PerfilDTO(usuario, inscricoes, meusEventos);
    }
}