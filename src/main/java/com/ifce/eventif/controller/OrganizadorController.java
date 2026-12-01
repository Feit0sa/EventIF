package com.ifce.eventif.controller;

import com.ifce.eventif.dto.AtividadeFormDTO;
import com.ifce.eventif.dto.EventoFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Atividade;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.TipoAtividade;
import com.ifce.eventif.service.AtividadeService;
import com.ifce.eventif.service.CategoriaService;
import com.ifce.eventif.service.EventoService;
import com.ifce.eventif.service.InscricaoService;
import com.ifce.eventif.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
@RequestMapping("/organizador")
public class OrganizadorController {

    private static final String FORM_EVENTO = "organizador/evento-form";
    private static final String FORM_ATIVIDADE = "organizador/atividade-form";

    private final EventoService eventoService;
    private final AtividadeService atividadeService;
    private final InscricaoService inscricaoService;
    private final CategoriaService categoriaService;

    public OrganizadorController(EventoService eventoService,
                                 AtividadeService atividadeService,
                                 InscricaoService inscricaoService,
                                 CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.atividadeService = atividadeService;
        this.inscricaoService = inscricaoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/meus-eventos")
    public String meusEventos(Model model) {
        model.addAttribute("eventos", eventoService.listarDoOrganizador(SecurityUtils.emailAtual()));
        return "organizador/meus-eventos";
    }

    @GetMapping("/eventos/novo")
    public String novoEvento(Model model) {
        model.addAttribute("eventoForm", EventoFormDTO.vazio());
        model.addAttribute("categorias", categoriaService.listar());
        return FORM_EVENTO;
    }

    @PostMapping("/eventos")
    public String criarEvento(@Valid @ModelAttribute("eventoForm") EventoFormDTO form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        model.addAttribute("categorias", categoriaService.listar());
        if (br.hasErrors()) return FORM_EVENTO;
        try {
            Evento e = eventoService.criar(form, SecurityUtils.emailAtual());
            ra.addFlashAttribute("sucesso", "Evento criado como rascunho. Agora cadastre as atividades.");
            return "redirect:/organizador/eventos/" + e.getId() + "/editar";
        } catch (RegraNegocioException ex) {
            br.reject("regra", ex.getMessage());
            return FORM_EVENTO;
        }
    }

    @GetMapping("/eventos/{id}/editar")
    public String editarEvento(@PathVariable Long id, Model model) {
        Evento e = eventoService.buscarDoOrganizador(id, SecurityUtils.emailAtual());
        model.addAttribute("evento", e);
        model.addAttribute("eventoForm", new EventoFormDTO(e));
        model.addAttribute("categorias", categoriaService.listar());
        return FORM_EVENTO;
    }

    @PostMapping("/eventos/{id}")
    public String atualizarEvento(@PathVariable Long id,
                                  @Valid @ModelAttribute("eventoForm") EventoFormDTO form, BindingResult br,
                                  Model model, RedirectAttributes ra) {
        String email = SecurityUtils.emailAtual();
        Evento e = eventoService.buscarDoOrganizador(id, email);
        model.addAttribute("evento", e);
        model.addAttribute("categorias", categoriaService.listar());
        if (br.hasErrors()) return FORM_EVENTO;
        try {
            eventoService.atualizar(id, form, email);
            ra.addFlashAttribute("sucesso", "Evento atualizado com sucesso.");
            return "redirect:/organizador/eventos/" + id + "/editar";
        } catch (RegraNegocioException ex) {
            br.reject("regra", ex.getMessage());
            return FORM_EVENTO;
        }
    }

    @PostMapping("/eventos/{id}/excluir")
    public String excluirEvento(@PathVariable Long id, RedirectAttributes ra) {
        eventoService.excluir(id, SecurityUtils.emailAtual());
        ra.addFlashAttribute("sucesso", "Evento excluído.");
        return "redirect:/organizador/meus-eventos";
    }

    @PostMapping("/eventos/{id}/publicar")
    public String publicar(@PathVariable Long id, RedirectAttributes ra) {
        eventoService.publicar(id, SecurityUtils.emailAtual());
        ra.addFlashAttribute("sucesso", "Evento publicado. Ele já aparece na página inicial.");
        return "redirect:/organizador/eventos/" + id + "/editar";
    }

    @PostMapping("/eventos/{id}/encerrar")
    public String encerrar(@PathVariable Long id, RedirectAttributes ra) {
        eventoService.encerrar(id, SecurityUtils.emailAtual());
        ra.addFlashAttribute("sucesso", "Evento encerrado. Os certificados já podem ser emitidos.");
        return "redirect:/organizador/eventos/" + id + "/editar";
    }

    @GetMapping("/eventos/{id}/atividades/nova")
    public String novaAtividade(@PathVariable Long id, Model model) {
        eventoService.buscarDoOrganizador(id, SecurityUtils.emailAtual());
        model.addAttribute("atividadeForm", AtividadeFormDTO.vazio());
        model.addAttribute("eventoId", id);
        model.addAttribute("tipos", TipoAtividade.values());
        return FORM_ATIVIDADE;
    }

    @PostMapping("/eventos/{id}/atividades")
    public String criarAtividade(@PathVariable Long id,
                                 @Valid @ModelAttribute("atividadeForm") AtividadeFormDTO form, BindingResult br,
                                 Model model, RedirectAttributes ra) {
        model.addAttribute("eventoId", id);
        model.addAttribute("tipos", TipoAtividade.values());
        if (br.hasErrors()) return FORM_ATIVIDADE;
        try {
            atividadeService.criar(id, form, SecurityUtils.emailAtual());
            ra.addFlashAttribute("sucesso", "Atividade adicionada.");
            return "redirect:/organizador/eventos/" + id + "/editar";
        } catch (RegraNegocioException ex) {
            br.reject("regra", ex.getMessage());
            return FORM_ATIVIDADE;
        }
    }

    @GetMapping("/atividades/{id}/editar")
    public String editarAtividade(@PathVariable Long id, Model model) {
        Atividade a = atividadeService.buscarDoOrganizador(id, SecurityUtils.emailAtual());
        model.addAttribute("atividadeForm", new AtividadeFormDTO(a));
        model.addAttribute("eventoId", a.getEvento().getId());
        model.addAttribute("atividadeId", id);
        model.addAttribute("tipos", TipoAtividade.values());
        return FORM_ATIVIDADE;
    }

    @PostMapping("/atividades/{id}")
    public String atualizarAtividade(@PathVariable Long id,
                                     @Valid @ModelAttribute("atividadeForm") AtividadeFormDTO form, BindingResult br,
                                     Model model, RedirectAttributes ra) {
        String email = SecurityUtils.emailAtual();
        Atividade a = atividadeService.buscarDoOrganizador(id, email);
        model.addAttribute("eventoId", a.getEvento().getId());
        model.addAttribute("atividadeId", id);
        model.addAttribute("tipos", TipoAtividade.values());
        if (br.hasErrors()) return FORM_ATIVIDADE;
        try {
            Long eventoId = atividadeService.atualizar(id, form, email);
            ra.addFlashAttribute("sucesso", "Atividade atualizada.");
            return "redirect:/organizador/eventos/" + eventoId + "/editar";
        } catch (RegraNegocioException ex) {
            br.reject("regra", ex.getMessage());
            return FORM_ATIVIDADE;
        }
    }

    @PostMapping("/atividades/{id}/excluir")
    public String excluirAtividade(@PathVariable Long id, RedirectAttributes ra) {
        Long eventoId = atividadeService.excluir(id, SecurityUtils.emailAtual());
        ra.addFlashAttribute("sucesso", "Atividade excluída.");
        return "redirect:/organizador/eventos/" + eventoId + "/editar";
    }

    @GetMapping("/atividades/{id}/inscritos")
    public String listarInscritos(@PathVariable Long id, Model model) {
        Atividade atividade = atividadeService.buscarDoOrganizador(id, SecurityUtils.emailAtual());
        model.addAttribute("atividade", atividade);
        model.addAttribute("inscricoes", atividade.getInscricoesOrdenadas());
        return "organizador/inscritos";
    }

    @PostMapping("/atividades/{id}/presenca")
    public String presenca(@PathVariable Long id,
                           @RequestParam(name = "presentes", required = false) Set<Long> presentes,
                           RedirectAttributes ra) {
        inscricaoService.registrarPresenca(SecurityUtils.emailAtual(), id, presentes);
        ra.addFlashAttribute("sucesso", "Presenças atualizadas com sucesso.");
        return "redirect:/organizador/atividades/" + id + "/inscritos";
    }
}