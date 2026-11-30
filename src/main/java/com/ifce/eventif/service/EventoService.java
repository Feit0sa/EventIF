package com.ifce.eventif.service;

import com.ifce.eventif.dto.EventoFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Atividade;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.StatusEvento;
import com.ifce.eventif.model.Usuario;
import com.ifce.eventif.repository.EventoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDateTime;

@Service
public class EventoService {

    public static final int TAMANHO_PAGINA = 10;

    private final EventoRepository eventoRepository;
    private final CategoriaService categoriaService;
    private final UsuarioRepository usuarioRepository;

    public EventoService(EventoRepository eventoRepository,
                         CategoriaService categoriaService,
                         UsuarioRepository usuarioRepository) {
        this.eventoRepository = eventoRepository;
        this.categoriaService = categoriaService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<Evento> listarPublicados(Long categoriaId, int pagina) {
        Pageable p = PageRequest.of(Math.max(pagina, 0), TAMANHO_PAGINA, Sort.by("dataInicio"));
        return categoriaId == null
                ? eventoRepository.findByStatus(StatusEvento.PUBLICADO, p)
                : eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, p);
    }

    @Transactional(readOnly = true)
    public Evento buscar(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    }

    @Transactional(readOnly = true)
    public Evento buscarParaVisualizar(Long id, String email) {
        Evento e = buscar(id);
        if (e.getStatus() == StatusEvento.RASCUNHO && (email == null || !eDono(e, email))) {
            throw new AccessDeniedException("Evento ainda não publicado.");
        }
        return e;
    }

    @Transactional(readOnly = true)
    public Evento buscarDoOrganizador(Long id, String email) {
        Evento e = buscar(id);
        if (!eDono(e, email)) {
            throw new AccessDeniedException("Este evento pertence a outro organizador.");
        }
        return e;
    }

    @Transactional(readOnly = true)
    public List<Evento> listarDoOrganizador(String email) {
        Usuario u = usuario(email);
        return eventoRepository.findByOrganizadorIdOrderByDataInicioDesc(u.getId());
    }

    @Transactional
    public Evento criar(EventoFormDTO form, String email) {
        validarPeriodo(form);
        if (form.dataInicio().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("A data de início do evento não pode estar no passado.");
        }
        Evento e = new Evento();
        aplicar(e, form);
        e.setOrganizador(usuario(email));
        e.setStatus(StatusEvento.RASCUNHO);
        return eventoRepository.save(e);
    }

    @Transactional
    public Evento atualizar(Long id, EventoFormDTO form, String email) {
        Evento e = buscarDoOrganizador(id, email);
        exigirNaoEncerrado(e);
        validarPeriodo(form);
        for (Atividade a : e.getAtividades()) {
            if (a.getInicio().isBefore(form.dataInicio()) || a.getFim().isAfter(form.dataFim())) {
                throw new RegraNegocioException("O novo período deixaria a atividade \"" + a.getTitulo()
                        + "\" fora do evento. Ajuste a atividade antes.");
            }
        }
        aplicar(e, form);
        return e;
    }

    @Transactional
    public void excluir(Long id, String email) {
        eventoRepository.delete(buscarDoOrganizador(id, email));
    }

    @Transactional
    public void publicar(Long id, String email) {
        Evento e = buscarDoOrganizador(id, email);
        if (e.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Somente eventos em rascunho podem ser publicados.");
        }
        if (e.getAtividades().isEmpty()) {
            throw new RegraNegocioException("Cadastre ao menos uma atividade antes de publicar o evento.");
        }
        e.setStatus(StatusEvento.PUBLICADO);
    }

    @Transactional
    public void encerrar(Long id, String email) {
        Evento e = buscarDoOrganizador(id, email);
        if (e.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Somente eventos publicados podem ser encerrados.");
        }
        e.setStatus(StatusEvento.ENCERRADO);
    }

    public void exigirNaoEncerrado(Evento e) {
        if (e.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Evento encerrado não pode ser alterado.");
        }
    }

    private boolean eDono(Evento e, String email) {
        return e.getOrganizador().getEmail().equals(email);
    }

    private void validarPeriodo(EventoFormDTO f) {
        if (f.dataFim().isBefore(f.dataInicio())) {
            throw new RegraNegocioException("A data de término não pode ser anterior à data de início.");
        }
    }

    private void aplicar(Evento e, EventoFormDTO f) {
        e.setTitulo(f.titulo().trim());
        e.setDescricao(f.descricao().trim());
        e.setLocal(f.local().trim());
        e.setDataInicio(f.dataInicio());
        e.setDataFim(f.dataFim());
        e.setCategoria(categoriaService.buscar(f.categoriaId()));
    }

    private Usuario usuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }
}