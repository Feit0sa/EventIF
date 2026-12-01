package com.ifce.eventif.service;

import com.ifce.eventif.dto.PerfilDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilService {

    private final UsuarioService usuarioService;

    public PerfilService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public PerfilDTO carregar(String email) {
        return new PerfilDTO(usuarioService.buscarPorEmail(email));
    }
}