package com.ifce.eventif.controller;

import com.ifce.eventif.dto.PaginaInicialDTO;
import com.ifce.eventif.service.EventoConsultaService;
import com.ifce.eventif.util.SecurityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final EventoConsultaService consultaService;

    public HomeController(EventoConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(required = false) Long categoria,
                        Model model) {
        PaginaInicialDTO pagina = consultaService.paginaInicial(categoria, page, SecurityUtils.emailAtual());
        model.addAttribute("eventos", pagina.eventos());
        model.addAttribute("categorias", pagina.categorias());
        model.addAttribute("categoriaId", pagina.categoriaId());
        model.addAttribute("inscritosIds", pagina.inscritosIds());
        return "index";
    }
}