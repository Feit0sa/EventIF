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
    private final InscricaoService inscricaoService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder,
                          InscricaoService inscricaoService) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
        this.inscricaoService = inscricaoService;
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
    public boolean alternarOrganizador(String adminEmail, Long usuarioId) {
        Usuario alvo = buscarPorId(usuarioId);

        if (alvo.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new RegraNegocioException("Você não pode alterar o próprio perfil de organizador.");
        }

        Perfil organizador = perfil(Perfil.ORGANIZADOR);

        if (alvo.temPerfil(Perfil.ORGANIZADOR)) {
            alvo.getPerfis().removeIf(p -> p.getNome().equals(Perfil.ORGANIZADOR));

            if (!alvo.temPerfil(Perfil.ADMIN)) {
                alvo.getPerfis().add(perfil(Perfil.PARTICIPANTE));
            }
            return false;
        }

        if (alvo.temPerfil(Perfil.PARTICIPANTE)) {
            inscricaoService.cancelarTodasDoUsuario(alvo.getEmail());
            alvo.getPerfis().removeIf(p -> p.getNome().equals(Perfil.PARTICIPANTE));
        }

        alvo.getPerfis().add(organizador);
        return true;
    }

    @Transactional
    public boolean alternarAtivo(String adminEmail, Long usuarioId) {
        Usuario alvo = buscarPorId(usuarioId);

        if (alvo.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new RegraNegocioException("Você não pode desativar a própria conta.");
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