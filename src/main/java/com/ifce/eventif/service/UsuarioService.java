package com.ifce.eventif.service;

import com.ifce.eventif.dto.CadastroFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Perfil;
import com.ifce.eventif.model.Usuario;
import com.ifce.eventif.repository.PerfilRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(CadastroFormDTO form) {
        String email = form.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este e-mail.");
        }
        Usuario u = new Usuario();
        u.setNome(form.nome().trim());
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(form.senha()));
        u.setAtivo(true);
        u.getPerfis().add(perfil(Perfil.PARTICIPANTE));
        return usuarioRepository.save(u);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    @Transactional
    public void atualizarNome(String email, String nome) {
        buscarPorEmail(email).setNome(nome.trim());
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public void alterarNivel(String adminEmail, Long usuarioId, String nomePerfil) {
        Usuario alvo = buscarPorId(usuarioId);
        if (alvo.getEmail().equals(adminEmail)) {
            throw new RegraNegocioException("Você não pode alterar o seu próprio nível de acesso.");
        }
        Perfil novo = perfilRepository.findByNome(nomePerfil)
                .orElseThrow(() -> new RegraNegocioException("Nível de acesso inválido."));
        alvo.getPerfis().clear();
        alvo.getPerfis().add(novo);
    }

    @Transactional
    public boolean alternarAtivo(String adminEmail, Long usuarioId) {
        Usuario alvo = buscarPorId(usuarioId);
        if (alvo.getEmail().equals(adminEmail)) {
            throw new RegraNegocioException("Você não pode desativar a sua própria conta.");
        }
        alvo.setAtivo(!alvo.isAtivo());
        return alvo.isAtivo();
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    private Perfil perfil(String nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil não cadastrado: " + nome));
    }
}