package com.ifce.eventif.controller;

import com.ifce.eventif.service.InscricaoService;
import com.ifce.eventif.util.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('PARTICIPANTE')")
public class MinhasInscricoesController {

    private final InscricaoService inscricaoService;

    public MinhasInscricoesController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/minhas-inscricoes")
    public String minhasInscricoes(Model model) {
        model.addAttribute("inscricoes", inscricaoService.listarMinhasInscricoes(SecurityUtils.emailAtual()));
        return "inscricoes/minhas";
    }
}