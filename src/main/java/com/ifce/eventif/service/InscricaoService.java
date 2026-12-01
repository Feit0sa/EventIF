package com.ifce.eventif.service;

import com.ifce.eventif.dto.AtividadeViewDTO;
import com.ifce.eventif.dto.MinhaInscricaoViewDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventoService eventoService;
    private final AtividadeService atividadeService;
    private final ListaEsperaRepository listaEsperaRepository;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            AtividadeRepository atividadeRepository,
                            EventoRepository eventoRepository,
                            UsuarioRepository usuarioRepository,
                            EventoService eventoService,
                            AtividadeService atividadeService,
                            ListaEsperaRepository listaEsperaRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventoService = eventoService;
        this.atividadeService = atividadeService;
        this.listaEsperaRepository = listaEsperaRepository;
    }

    @Transactional
    public boolean inscreverAtividade(String email, Long atividadeId) {
        Usuario u = usuarioParticipante(email);
        Atividade a = atividadeRepository.findByIdForUpdate(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
        return registrar(u, a);
    }

    @Transactional
    public int inscreverEvento(String email, Long eventoId) {
        Usuario u = usuarioParticipante(email);
        Evento ev = eventoService.buscar(eventoId);
        if (ev.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em eventos publicados.");
        }
        if (ev.getAtividades().isEmpty()) {
            throw new RegraNegocioException("Este evento não possui atividades disponíveis para inscrição.");
        }
        List<Atividade> pendentes = ev.getAtividades().stream()
                .filter(a -> !inscricaoRepository.existsByUsuarioIdAndAtividadeId(u.getId(), a.getId()))
                .filter(a -> !listaEsperaRepository.existsByUsuarioIdAndAtividadeId(u.getId(), a.getId()))
                .toList();
        if (pendentes.isEmpty()) {
            throw new RegraNegocioException("Você já está inscrito ou na lista de espera de todas as atividades deste evento.");
        }
        int naListaDeEspera = 0;
        for (Atividade a : pendentes) {
            Atividade travada = atividadeRepository.findByIdForUpdate(a.getId())
                    .orElseThrow();

            if (registrar(u, travada)) {
                naListaDeEspera++;
            }
        }
        return naListaDeEspera;
    }

    private boolean registrar(Usuario u, Atividade a) {
        validarInscricao(u, a);
        if (inscricaoRepository.countByAtividadeId(a.getId()) >= a.getVagas()) {
            ListaEspera entrada = new ListaEspera();
            entrada.setUsuario(u);
            entrada.setAtividade(a);
            entrada.setDataHora(LocalDateTime.now());
            listaEsperaRepository.save(entrada);
            return true;
        }
        salvarInscricao(u, a);
        return false;
    }

    private void validarInscricao(Usuario u, Atividade a) {
        if (a.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(u.getId(), a.getId())) {
            throw new RegraNegocioException("Você já está inscrito na atividade \"" + a.getTitulo() + "\".");
        }
        if (listaEsperaRepository.existsByUsuarioIdAndAtividadeId(u.getId(), a.getId())) {
            throw new RegraNegocioException("Você já está na lista de espera da atividade \"" + a.getTitulo() + "\".");
        }
        if (inscricaoRepository.existeInscricaoEmHorarioSobreposto(u.getId(), a.getInicio(), a.getFim())) {
            throw new RegraNegocioException("Você já possui inscrição em outra atividade que ocorre nesse horário.");
        }
    }

    private void salvarInscricao(Usuario u, Atividade a) {
        Inscricao i = new Inscricao();
        i.setUsuario(u);
        i.setAtividade(a);
        i.setDataHora(LocalDateTime.now());
        i.setPresente(false);
        inscricaoRepository.save(i);
        a.getInscricoes().add(i);
    }

    @Transactional
    public void cancelarAtividade(String email, Long atividadeId) {
        Usuario u = usuario(email);
        Atividade a = atividadeRepository.findByIdForUpdate(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
        Inscricao i = inscricaoRepository.findByUsuarioIdAndAtividadeId(u.getId(), atividadeId)
                .orElseThrow(() -> new RegraNegocioException("Inscrição não encontrada."));
        validarCancelamento(i);
        remover(i);
        promoverProximo(a);
    }

    @Transactional
    public void cancelarEvento(String email, Long eventoId) {
        Usuario u = usuario(email);
        List<Inscricao> lista = inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId);
        List<ListaEspera> naFila = listaEsperaRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId);
        if (lista.isEmpty() && naFila.isEmpty()) {
            throw new RegraNegocioException("Você não possui inscrição neste evento.");
        }
        List<Long> idsAtividades = Stream.concat(
                        lista.stream().map(i -> i.getAtividade().getId()),
                        naFila.stream().map(l -> l.getAtividade().getId()))
                .distinct()
                .sorted()
                .toList();

        List<Atividade> atividades = idsAtividades.stream()
                .map(id -> atividadeRepository.findByIdForUpdate(id).orElseThrow())
                .toList();

        lista.forEach(this::validarCancelamento);
        lista.forEach(this::remover);
        listaEsperaRepository.deleteByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId);
        atividades.forEach(this::promoverProximo);
    }

    @Transactional
    public void cancelarTodasDoUsuario(String email) {
        Usuario u = usuario(email);
        List<Inscricao> inscricoes = inscricaoRepository.findByUsuarioId(u.getId());
        List<ListaEspera> fila = listaEsperaRepository.findByUsuarioId(u.getId());

        Set<Long> atividadeIds = Stream.concat(
                        inscricoes.stream().map(i -> i.getAtividade().getId()),
                        fila.stream().map(l -> l.getAtividade().getId()))
                .collect(Collectors.toSet());

        List<Atividade> atividades = atividadeIds.stream()
                .sorted()
                .map(id -> atividadeRepository.findByIdForUpdate(id).orElseThrow())
                .toList();

        inscricoes.forEach(this::remover);
        listaEsperaRepository.deleteAll(fila);
        atividades.forEach(this::promoverProximo);
    }

    @Transactional
    public void sairListaEspera(String email, Long atividadeId) {
        Usuario u = usuario(email);
        Atividade a = atividadeRepository.findByIdForUpdate(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));

        if (!listaEsperaRepository.existsByUsuarioIdAndAtividadeId(u.getId(), atividadeId)) {
            throw new RegraNegocioException("Você não está na lista de espera desta atividade.");
        }

        listaEsperaRepository.deleteByUsuarioIdAndAtividadeId(u.getId(), atividadeId);
        promoverProximo(a);
    }

    @Transactional(readOnly = true)
    public Set<Long> atividadesNaListaDeEspera(String email, Long eventoId) {
        Usuario u = usuario(email);
        return listaEsperaRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId)
                .stream()
                .map(l -> l.getAtividade().getId())
                .collect(Collectors.toSet());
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

    private void promoverProximo(Atividade atividade) {
        while (inscricaoRepository.countByAtividadeId(atividade.getId()) < atividade.getVagas()) {
            ListaEspera proximo = listaEsperaRepository
                    .findFirstByAtividadeIdOrderByDataHoraAscIdAsc(atividade.getId())
                    .orElse(null);

            if (proximo == null) {
                return;
            }

            Usuario candidato = proximo.getUsuario();
            listaEsperaRepository.delete(proximo);

            if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO
                    || !LocalDateTime.now().isBefore(atividade.getInicio())
                    || inscricaoRepository.existeInscricaoEmHorarioSobreposto(candidato.getId(), atividade.getInicio(), atividade.getFim())) {
                continue;
            }

            salvarInscricao(candidato, atividade);
        }
    }

    @Transactional
    public Long registrarPresenca(String emailOrganizador, Long atividadeId, Set<Long> presentesIds) {
        Atividade a = atividadeService.buscarDoOrganizador(atividadeId, emailOrganizador);
        Evento evento = a.getEvento();
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Não é possível confirmar presenças de um evento encerrado ou não publicado.");
        }
        if (!LocalDateTime.now().isBefore(evento.getDataFim())) {
            throw new RegraNegocioException("O prazo para confirmar presenças deste evento terminou.");
        }

        List<Inscricao> inscricoes = a.getInscricoes();
        Set<Long> idsValidos = inscricoes.stream().map(Inscricao::getId).collect(Collectors.toSet());
        Set<Long> idsSelecionados = presentesIds == null ? Set.of() : presentesIds;

        if (!idsValidos.containsAll(idsSelecionados)) {
            throw new RegraNegocioException("A lista contém participantes inválidos para esta atividade.");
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
        Usuario u = usuarioParticipante(email);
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
                .map(i -> new AtividadeViewDTO(i.getAtividade().getTitulo(), i.isPresente()))
                .toList();
        return new MinhaInscricaoViewDTO(e, status, acao, atividades);
    }

    private Usuario usuarioParticipante(String email) {
        Usuario u = usuario(email);

        if (!u.temPerfil(Perfil.PARTICIPANTE) || u.temPerfil(Perfil.ORGANIZADOR) || u.temPerfil(Perfil.ADMIN)) {
            throw new RegraNegocioException("Apenas participantes podem realizar inscrições.");
        }

        return u;
    }

    private Usuario usuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }
}