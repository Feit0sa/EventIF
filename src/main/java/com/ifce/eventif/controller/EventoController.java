package com.ifce.eventif.controller;

import com.ifce.eventif.dto.DetalhesEventoDTO;
import com.ifce.eventif.service.EventoConsultaService;
import com.ifce.eventif.util.SecurityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EventoController {

    private final EventoConsultaService consultaService;

    public EventoController(EventoConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        DetalhesEventoDTO detalhes = consultaService.detalhar(id, SecurityUtils.emailAtual());
        model.addAttribute("evento", detalhes.evento());
        model.addAttribute("dono", detalhes.dono());
        model.addAttribute("atividadesInscritas", detalhes.atividadesInscritas());
        model.addAttribute("atividadesNaListaDeEspera", detalhes.atividadesNaListaDeEspera());
        model.addAttribute("eventoInscrito", detalhes.eventoInscrito());
        model.addAttribute("eventoCompleto", detalhes.eventoCompleto());
        return "evento/detalhes";
    }
}