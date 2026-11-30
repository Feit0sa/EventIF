package com.ifce.eventif.service;

import com.ifce.eventif.dto.AtividadeViewDTO;
import com.ifce.eventif.dto.MinhaInscricaoViewDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.AtividadeRepository;
import com.ifce.eventif.repository.EventoRepository;
import com.ifce.eventif.repository.InscricaoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventoService eventoService;
    private final AtividadeService atividadeService;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            AtividadeRepository atividadeRepository,
                            EventoRepository eventoRepository,
                            UsuarioRepository usuarioRepository,
                            EventoService eventoService,
                            AtividadeService atividadeService) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventoService = eventoService;
        this.atividadeService = atividadeService;
    }

    @Transactional
    public void inscreverAtividade(String email, Long atividadeId) {
        Usuario u = usuario(email);
        Atividade a = atividadeRepository.findByIdForUpdate(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
        registrar(u, a);
    }

    @Transactional
    public void inscreverEvento(String email, Long eventoId) {
        Usuario u = usuario(email);
        Evento ev = eventoService.buscar(eventoId);
        if (ev.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em eventos publicados.");
        }
        if (ev.getAtividades().isEmpty()) {
            throw new RegraNegocioException("Este evento ainda não possui atividades.");
        }
        List<Atividade> pendentes = ev.getAtividades().stream()
                .filter(a -> !inscricaoRepository.existsByUsuarioIdAndAtividadeId(u.getId(), a.getId()))
                .toList();
        if (pendentes.isEmpty()) {
            throw new RegraNegocioException("Você já está inscrito em todas as atividades deste evento.");
        }
        for (Atividade a : pendentes) {
            Atividade travada = atividadeRepository.findByIdForUpdate(a.getId())
                    .orElseThrow();
            registrar(u, travada);
        }
    }

    private void registrar(Usuario u, Atividade a) {
        if (a.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(
                u.getId(), a.getId())) {
            throw new RegraNegocioException("Você já está inscrito na atividade \"" + a.getTitulo() + "\".");
        }
        if (inscricaoRepository.countByAtividadeId(a.getId()) >= a.getVagas()) {
            throw new RegraNegocioException(
                    "Vagas esgotadas na atividade \"" + a.getTitulo() + "\".");
        }
        Inscricao i = new Inscricao();
        i.setUsuario(u);
        i.setAtividade(a);
        i.setDataHora(LocalDateTime.now());
        i.setPresente(false);
        inscricaoRepository.save(i);
    }

    @Transactional
    public void cancelarAtividade(String email, Long atividadeId) {
        Usuario u = usuario(email);
        Inscricao i = inscricaoRepository
                .findByUsuarioIdAndAtividadeId(u.getId(), atividadeId)
                .orElseThrow(() -> new RegraNegocioException("Inscrição não encontrada."));
        validarCancelamento(i);
        remover(i);
    }

    @Transactional
    public void cancelarEvento(String email, Long eventoId) {
        Usuario u = usuario(email);
        List<Inscricao> lista = inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId);
        if (lista.isEmpty()) {
            throw new RegraNegocioException("Você não possui inscrição neste evento.");
        }
        lista.forEach(this::validarCancelamento);
        lista.forEach(this::remover);
    }

    private void validarCancelamento(Inscricao i) {
        Atividade a = i.getAtividade();
        if (!LocalDateTime.now().isBefore(a.getInicio())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do início da atividade \"" + a.getTitulo() + "\".");
        }
        if (i.isPresente()) {
            throw new RegraNegocioException("Sua presença na atividade \"" + a.getTitulo() + "\" já foi confirmada.");
        }
    }

    private void remover(Inscricao i) {
        i.getAtividade().getInscricoes().remove(i);
        inscricaoRepository.delete(i);
    }

    @Transactional
    public Long registrarPresenca(String emailOrganizador, Long atividadeId, Set<Long> presentesIds) {
        Atividade a = atividadeService.buscarDoOrganizador(
                atividadeId, emailOrganizador);
        Evento evento = a.getEvento();
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Não é possível confirmar presenças de um evento encerrado ou não publicado.");
        }
        if (!LocalDateTime.now().isBefore(evento.getDataFim())) {
            throw new RegraNegocioException("O prazo para confirmar presenças deste evento terminou.");
        }
        if (presentesIds == null || presentesIds.isEmpty()) {
            throw new RegraNegocioException("Selecione pelo menos um participante para confirmar a presença.");
        }

        List<Inscricao> inscricoes = a.getInscricoes();
        Set<Long> idsValidos = inscricoes.stream()
                .map(Inscricao::getId)
                .collect(Collectors.toSet());
        Set<Long> idsSelecionados = presentesIds.stream()
                .filter(idsValidos::contains)
                .collect(Collectors.toSet());

        if (idsSelecionados.isEmpty()) {
            throw new RegraNegocioException("Nenhum participante válido foi selecionado.");
        }
        for (Inscricao inscricao : inscricoes) {
            inscricao.setPresente(idsSelecionados.contains(inscricao.getId()));
        }
        inscricaoRepository.saveAll(inscricoes);

        return evento.getId();
    }

    @Transactional(readOnly = true)
    public Set<Long> atividadesInscritas(String email, Long eventoId) {
        Usuario u = usuario(email);
        return inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId)
                .stream()
                .map(i -> i.getAtividade().getId())
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public Set<Long> eventosTotalmenteInscritos(String email) {
        Usuario u = usuario(email);
        return eventoRepository.findInscritosPor(u.getId()).stream()
                .filter(e -> inscricaoRepository
                        .countByUsuarioIdAndAtividadeEventoId(u.getId(), e.getId())
                        >= e.getAtividades().size())
                .map(Evento::getId)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<MinhaInscricaoViewDTO> listarMinhasInscricoes(String email) {
        Usuario u = usuario(email);
        return eventoRepository.findInscritosPor(u.getId()).stream()
                .map(e -> montarView(u, e))
                .toList();
    }

    private MinhaInscricaoViewDTO montarView(Usuario u, Evento e) {
        List<Inscricao> insc = inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), e.getId());
        long presencas = insc.stream()
                .filter(Inscricao::isPresente)
                .count();
        boolean encerrado = e.getStatus() == StatusEvento.ENCERRADO;

        String status;
        String acao;
        if (presencas > 0) {
            status = "Presença confirmada em " + presencas + " de " + insc.size() + " atividade(s)";
            acao = encerrado ? "CERTIFICADO" : "AGUARDANDO";
        } else if (encerrado) {
            status = "Evento encerrado – sem presença confirmada";
            acao = "INDISPONIVEL";
        } else {
            status = "Inscrito – aguardando participação";
            acao = "DESISTIR";
        }

        List<AtividadeViewDTO> atividades = insc.stream()
                .sorted(Comparator.comparing(i -> i.getAtividade().getInicio()))
                .map(i -> new AtividadeViewDTO(
                        i.getAtividade().getTitulo(),
                        i.isPresente()))
                .toList();
        return new MinhaInscricaoViewDTO(e, status, acao, atividades);
    }

    private Usuario usuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }
}