package com.ifce.eventif.config;

import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements ApplicationRunner {
    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${eventif.admin.senha:admin123}")
    private String senhaAdmin;

    public DataLoader(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository, EventoRepository eventoRepository, PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Perfil participante = obterPerfil(Perfil.PARTICIPANTE);
        Perfil organizadorPerfil = obterPerfil(Perfil.ORGANIZADOR);
        Perfil admin = obterPerfil(Perfil.ADMIN);

        Usuario administrador = obterUsuario("Administrador", "admin@eventif.com", senhaAdmin, admin);
        Usuario organizador = obterUsuario("Olívia Organizadora", "organizador@eventif.com", "organizador123", organizadorPerfil);
        obterUsuario("Paulo Participante", "participante@eventif.com", "participante123", participante);

        Categoria semana = obterCategoria("Semana Acadêmica");
        Categoria congresso = obterCategoria("Congresso");

        LocalDateTime base = LocalDate.now().plusDays(14).atTime(8, 0);
        criarEventoSeAusente("Semana de Computação 2026", "Palestras e minicursos sobre inteligência artificial, desenvolvimento web e carreira em tecnologia.", "Auditório Central – IFCE Fortaleza", semana, organizador, base, base.plusDays(2).withHour(18), 1);

        LocalDateTime base2 = base.plusDays(7);
        criarEventoSeAusente("Congresso de Engenharia de Software", "Dois dias de discussões sobre arquitetura, qualidade e metodologias ágeis.", "Centro de Eventos – IFCE Fortaleza", congresso, organizador, base2, base2.plusDays(1).withHour(18), 2);
    }

    private Perfil obterPerfil(String nome) {
        return perfilRepository.findByNome(nome).orElseGet(() -> perfilRepository.save(new Perfil(nome)));
    }

    private Usuario obterUsuario(String nome, String email, String senha, Perfil perfil) {
        Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario novo = new Usuario();
            novo.setNome(nome);
            novo.setEmail(email);
            novo.setSenha(passwordEncoder.encode(senha));
            novo.setAtivo(true);
            return novo;
        });
        usuario.getPerfis().add(perfil);
        return usuarioRepository.save(usuario);
    }

    private Categoria obterCategoria(String nome) {
        return categoriaRepository.findAll().stream()
                .filter(c -> c.getNome().equalsIgnoreCase(nome))
                .findFirst()
                .orElseGet(() -> categoriaRepository.save(new Categoria(nome)));
    }

    private void criarEventoSeAusente(String titulo, String descricao, String local, Categoria categoria, Usuario organizador, LocalDateTime inicio, LocalDateTime fim, int modelo) {
        if (eventoRepository.existsByTituloIgnoreCase(titulo)) return;

        Evento evento = new Evento();
        evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setLocal(local);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        evento.setDataInicio(inicio);
        evento.setDataFim(fim);
        evento.setStatus(StatusEvento.PUBLICADO);

        if (modelo == 1) {
            adicionarAtividade(evento, "Inteligência Artificial na prática", TipoAtividade.PALESTRA, "Dra. Ana Lima", inicio.withHour(9), inicio.withHour(11), 2, 40);
            adicionarAtividade(evento, "Spring Boot do zero", TipoAtividade.MINICURSO, "Prof. Carlos Souza", inicio.plusDays(1).withHour(14), inicio.plusDays(1).withHour(18), 4, 20);
        } else {
            adicionarAtividade(evento, "Arquitetura de software moderna", TipoAtividade.PALESTRA, "Dr. Rafael Torres", inicio.withHour(9), inicio.withHour(12), 3, 60);
            adicionarAtividade(evento, "Testes automatizados com JUnit", TipoAtividade.OFICINA, "Profa. Marina Costa", inicio.plusDays(1).withHour(9), inicio.plusDays(1).withHour(13), 4, 15);
        }
        eventoRepository.save(evento);
    }

    private void adicionarAtividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante, LocalDateTime inicio, LocalDateTime fim, int cargaHoraria, int vagas) {
        Atividade atividade = new Atividade();
        atividade.setEvento(evento);
        atividade.setTitulo(titulo);
        atividade.setTipo(tipo);
        atividade.setMinistrante(ministrante);
        atividade.setInicio(inicio);
        atividade.setFim(fim);
        atividade.setCargaHoraria(cargaHoraria);
        atividade.setVagas(vagas);
        evento.getAtividades().add(atividade);
    }
}