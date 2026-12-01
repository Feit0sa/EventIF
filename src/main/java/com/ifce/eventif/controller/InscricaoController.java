package com.ifce.eventif.controller;

import com.ifce.eventif.service.CertificadoService;
import com.ifce.eventif.service.InscricaoService;
import com.ifce.eventif.util.SecurityUtils;
import com.ifce.eventif.util.Web;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('PARTICIPANTE')")
public class InscricaoController {

    private final InscricaoService inscricaoService;
    private final CertificadoService certificadoService;

    public InscricaoController(InscricaoService inscricaoService,
                               CertificadoService certificadoService) {
        this.inscricaoService = inscricaoService;
        this.certificadoService = certificadoService;
    }

    @PostMapping("/inscricoes/evento/{id}")
    public String inscreverEvento(@PathVariable Long id, HttpServletRequest req, RedirectAttributes ra) {
        int naListaDeEspera = inscricaoService.inscreverEvento(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", naListaDeEspera == 0
                ? "Inscrição realizada com sucesso!"
                : "Inscrição realizada. Você entrou na lista de espera de " + naListaDeEspera + " atividade(s).");
        return Web.voltar(req, "/");
    }


    @PostMapping("/inscricoes/atividade/{id}")
    public String inscreverAtividade(@PathVariable Long id, HttpServletRequest req, RedirectAttributes ra) {
        boolean naListaDeEspera = inscricaoService.inscreverAtividade(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", naListaDeEspera
                ? "Vagas esgotadas. Você entrou na lista de espera da atividade."
                : "Inscrição na atividade realizada com sucesso!");
        return Web.voltar(req, "/");
    }

    @PostMapping("/inscricoes/evento/{id}/cancelar")
    public String cancelarEvento(@PathVariable Long id, HttpServletRequest req, RedirectAttributes ra) {
        inscricaoService.cancelarEvento(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", "Inscrição cancelada.");
        return Web.voltar(req, "/perfil");
    }

    @PostMapping("/inscricoes/atividade/{id}/cancelar")
    public String cancelarAtividade(@PathVariable Long id, HttpServletRequest req, RedirectAttributes ra) {
        inscricaoService.cancelarAtividade(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", "Inscrição na atividade cancelada.");
        return Web.voltar(req, "/perfil");
    }

    @GetMapping("/certificados/{eventoId}")
    public ResponseEntity<byte[]> certificado(@PathVariable Long eventoId) {
        byte[] pdf = certificadoService.gerar(SecurityUtils.emailAtual(), eventoId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("certificado-evento-" + eventoId + ".pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/inscricoes/atividade/{id}/lista-espera/cancelar")
    public String sairListaEspera(@PathVariable Long id, HttpServletRequest req, RedirectAttributes ra) {
        inscricaoService.sairListaEspera(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", "Você saiu da lista de espera.");
        return Web.voltar(req, "/");
    }
}