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

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository,
                      EventoRepository eventoRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Value("${eventif.admin.senha:admin123}")
    private String senhaAdmin;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Perfil participante = perfil(Perfil.PARTICIPANTE);
        Perfil organizadorPerfil = perfil(Perfil.ORGANIZADOR);
        Perfil admin = perfil(Perfil.ADMIN);

        if (usuarioRepository.count() > 0) return;

        usuarioRepository.save(usuario("Administrador", "admin@eventif.com", senhaAdmin, admin));
        Usuario organizador = usuarioRepository.save(
                usuario("Olívia Organizadora", "organizador@eventif.com", "organizador123", organizadorPerfil));
        usuarioRepository.save(
                usuario("Paulo Participante", "participante@eventif.com", "participante123", participante));

        Categoria semana = categoriaRepository.save(new Categoria("Semana Acadêmica"));
        Categoria congresso = categoriaRepository.save(new Categoria("Congresso"));

        LocalDateTime base = LocalDate.now().plusDays(14).atTime(8, 0);

        Evento e1 = evento("Semana de Computação 2026",
                "Palestras e minicursos sobre inteligência artificial, desenvolvimento web e carreira em tecnologia.",
                "Auditório Central – IFCE Fortaleza", semana, organizador, base, base.plusDays(2).withHour(18));
        atividade(e1, "Inteligência Artificial na prática", TipoAtividade.PALESTRA, "Dra. Ana Lima",
                base.withHour(9), base.withHour(11), 2, 40);
        atividade(e1, "Spring Boot do zero", TipoAtividade.MINICURSO, "Prof. Carlos Souza",
                base.plusDays(1).withHour(14), base.plusDays(1).withHour(18), 4, 20);
        eventoRepository.save(e1);

        LocalDateTime base2 = base.plusDays(7);
        Evento e2 = evento("Congresso de Engenharia de Software",
                "Dois dias de discussões sobre arquitetura, qualidade e metodologias ágeis.",
                "Centro de Eventos – IFCE Fortaleza", congresso, organizador, base2, base2.plusDays(1).withHour(18));
        atividade(e2, "Arquitetura de software moderna", TipoAtividade.PALESTRA, "Dr. Rafael Torres",
                base2.withHour(9), base2.withHour(12), 3, 60);
        atividade(e2, "Testes automatizados com JUnit", TipoAtividade.OFICINA, "Profa. Marina Costa",
                base2.plusDays(1).withHour(9), base2.plusDays(1).withHour(13), 4, 15);
        eventoRepository.save(e2);
    }

    private Perfil perfil(String nome) {
        return perfilRepository.findByNome(nome).orElseGet(() -> perfilRepository.save(new Perfil(nome)));
    }

    private Usuario usuario(String nome, String email, String senha, Perfil perfil) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(senha));
        u.setAtivo(true);
        u.getPerfis().add(perfil);
        return u;
    }

    private Evento evento(String titulo, String descricao, String local, Categoria cat, Usuario org,
                          LocalDateTime inicio, LocalDateTime fim) {
        Evento e = new Evento();
        e.setTitulo(titulo);
        e.setDescricao(descricao);
        e.setLocal(local);
        e.setCategoria(cat);
        e.setOrganizador(org);
        e.setDataInicio(inicio);
        e.setDataFim(fim);
        e.setStatus(StatusEvento.PUBLICADO);
        return e;
    }

    private void atividade(Evento e, String titulo, TipoAtividade tipo, String ministrante,
                           LocalDateTime inicio, LocalDateTime fim, int carga, int vagas) {
        Atividade a = new Atividade();
        a.setEvento(e);
        a.setTitulo(titulo);
        a.setTipo(tipo);
        a.setMinistrante(ministrante);
        a.setInicio(inicio);
        a.setFim(fim);
        a.setCargaHoraria(carga);
        a.setVagas(vagas);
        e.getAtividades().add(a);
    }
}