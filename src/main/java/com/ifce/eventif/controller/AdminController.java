package com.ifce.eventif.controller;

import com.ifce.eventif.dto.CategoriaFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.service.CategoriaService;
import com.ifce.eventif.service.UsuarioService;
import com.ifce.eventif.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public AdminController(CategoriaService categoriaService, UsuarioService usuarioService) {
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("categoriaForm", CategoriaFormDTO.vazio());
        model.addAttribute("categorias", categoriaService.listar());
        return "admin/categorias";
    }

    @PostMapping("/categorias")
    public String criarCategoria(@Valid @ModelAttribute("categoriaForm") CategoriaFormDTO form, BindingResult br,
                                 Model model, RedirectAttributes ra) {
        model.addAttribute("categorias", categoriaService.listar());
        if (br.hasErrors()) return "admin/categorias";
        try {
            categoriaService.criar(form.nome());
        } catch (RegraNegocioException ex) {
            br.addError(new FieldError("categoriaForm", "nome", ex.getMessage()));
            return "admin/categorias";
        }
        ra.addFlashAttribute("sucesso", "Categoria cadastrada.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/{id}")
    public String editarCategoria(@PathVariable Long id, @RequestParam String nome, RedirectAttributes ra) {
        boolean alterada = categoriaService.atualizar(id, nome);
        ra.addFlashAttribute("sucesso", alterada ? "Categoria atualizada." : "Nenhuma alteração foi realizada: o nome permanece igual.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/{id}/excluir")
    public String excluirCategoria(@PathVariable Long id, RedirectAttributes ra) {
        categoriaService.excluir(id);
        ra.addFlashAttribute("sucesso", "Categoria excluída.");
        return "redirect:/admin/categorias";
    }

    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/organizador")
    public String alternarOrganizador(@PathVariable Long id, RedirectAttributes ra
    ) {
        boolean organizador = usuarioService.alternarOrganizador(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", organizador ? "Perfil de organizador concedido." : "Perfil de organizador retirado.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/ativo")
    public String alternarAtivo(@PathVariable Long id, RedirectAttributes ra) {
        boolean ativo = usuarioService.alternarAtivo(SecurityUtils.emailAtual(), id);
        ra.addFlashAttribute("sucesso", ativo ? "Usuário reativado." : "Usuário desativado.");
        return "redirect:/admin/usuarios";
    }
}