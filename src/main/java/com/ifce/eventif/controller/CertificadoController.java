package com.ifce.eventif.controller;

import com.ifce.eventif.service.CertificadoConsultaService;
import com.ifce.eventif.util.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@PreAuthorize("hasRole('PARTICIPANTE')")
public class CertificadoController {

    private final CertificadoConsultaService certificadoService;

    public CertificadoController(CertificadoConsultaService certificadoService) {
        this.certificadoService = certificadoService;
    }

    @GetMapping("/certificados/{eventoId}/visualizar")
    public String visualizar(@PathVariable Long eventoId, Model model) {
        model.addAttribute("certificado", certificadoService.consultar(SecurityUtils.emailAtual(), eventoId));
        model.addAttribute("eventoId", eventoId);
        return "certificado";
    }
}