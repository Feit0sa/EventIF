package com.ifce.eventif.controller;

import com.ifce.eventif.dto.CadastroFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.service.UsuarioService;
import com.ifce.eventif.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return SecurityUtils.emailAtual() == null ? "login" : "redirect:/";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("cadastroForm", CadastroFormDTO.vazio());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("cadastroForm") CadastroFormDTO form,
                            BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) return "cadastro";
        try {
            usuarioService.cadastrar(form);
        } catch (RegraNegocioException ex) {
            br.rejectValue("email", "duplicado", ex.getMessage());
            return "cadastro";
        }
        ra.addFlashAttribute("sucesso", "Conta criada com sucesso! Faça login para continuar.");
        return "redirect:/login";
    }
}