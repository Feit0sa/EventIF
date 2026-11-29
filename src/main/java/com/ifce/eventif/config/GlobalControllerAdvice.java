package com.ifce.eventif.config;

import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Usuario;
import com.ifce.eventif.repository.UsuarioRepository;
import com.ifce.eventif.util.SecurityUtils;
import com.ifce.eventif.util.Web;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final UsuarioRepository usuarioRepository;

    public GlobalControllerAdvice(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }


    @ModelAttribute("usuarioLogado")
    public Usuario usuarioLogado() {
        String email = SecurityUtils.emailAtual();
        return email == null ? null : usuarioRepository.findByEmail(email).orElse(null);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public String regraNegocio(RegraNegocioException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("erro", ex.getMessage());
        return Web.voltar(request, "/");
    }
}