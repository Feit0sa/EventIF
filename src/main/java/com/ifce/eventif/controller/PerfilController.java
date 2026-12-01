package com.ifce.eventif.controller;

import com.ifce.eventif.dto.PerfilDTO;
import com.ifce.eventif.dto.PerfilFormDTO;
import com.ifce.eventif.service.PerfilService;
import com.ifce.eventif.service.UsuarioService;
import com.ifce.eventif.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilController {

    private final UsuarioService usuarioService;
    private final PerfilService perfilService;

    public PerfilController(UsuarioService usuarioService, PerfilService perfilService) {
        this.usuarioService = usuarioService;
        this.perfilService = perfilService;
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        PerfilDTO perfil = perfilService.carregar(SecurityUtils.emailAtual());
        model.addAttribute("perfilForm", new PerfilFormDTO(perfil.usuario().getNome()));
        return "perfil";
    }

    @PostMapping("/perfil")
    public String atualizar(@Valid @ModelAttribute("perfilForm") PerfilFormDTO form,
                            BindingResult br, Model model, RedirectAttributes ra) {
        String email = SecurityUtils.emailAtual();
        if (br.hasErrors()) {
            return "perfil";
        }
        usuarioService.atualizarNome(email, form.nome());
        ra.addFlashAttribute("sucesso", "Dados atualizados com sucesso.");
        return "redirect:/perfil";
    }
}