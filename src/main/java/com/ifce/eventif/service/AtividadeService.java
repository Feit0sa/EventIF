package com.ifce.eventif.service;

import com.ifce.eventif.dto.AtividadeFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Atividade;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.repository.AtividadeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;
    private final EventoService eventoService;

    public AtividadeService(AtividadeRepository atividadeRepository,
                            EventoService eventoService) {
        this.atividadeRepository = atividadeRepository;
        this.eventoService = eventoService;
    }

    /** RS05 também vale para atividades: só o organizador dono do evento acessa. */
    @Transactional(readOnly = true)
    public Atividade buscarDoOrganizador(Long atividadeId, String email) {
        Atividade a = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
        if (!a.getEvento().getOrganizador().getEmail().equals(email)) {
            throw new AccessDeniedException("Esta atividade pertence ao evento de outro organizador.");
        }
        return a;
    }

    @Transactional
    public Atividade criar(Long eventoId, AtividadeFormDTO form, String email) {
        Evento e = eventoService.buscarDoOrganizador(eventoId, email);
        eventoService.exigirNaoEncerrado(e);
        validar(e, form);
        Atividade a = new Atividade();
        a.setEvento(e);
        aplicar(a, form);
        return atividadeRepository.save(a);
    }

    @Transactional
    public Long atualizar(Long atividadeId, AtividadeFormDTO form, String email) {
        Atividade a = buscarDoOrganizador(atividadeId, email);
        eventoService.exigirNaoEncerrado(a.getEvento());
        validar(a.getEvento(), form);
        int inscritos = a.getInscricoes().size();
        if (form.vagas() < inscritos) {
            throw new RegraNegocioException("Já existem " + inscritos
                    + " inscritos nesta atividade; as vagas não podem ser menores que isso.");
        }
        aplicar(a, form);
        return a.getEvento().getId();
    }

    @Transactional
    public Long excluir(Long atividadeId, String email) {
        Atividade a = buscarDoOrganizador(atividadeId, email);
        eventoService.exigirNaoEncerrado(a.getEvento());
        Long eventoId = a.getEvento().getId();
        atividadeRepository.delete(a);
        return eventoId;
    }

    /** RN02: fim > início e atividade dentro do período do evento. */
    private void validar(Evento e, AtividadeFormDTO f) {
        if (!f.fim().isAfter(f.inicio())) {
            throw new RegraNegocioException("O término da atividade deve ser posterior ao início.");
        }
        if (f.inicio().isBefore(e.getDataInicio()) || f.fim().isAfter(e.getDataFim())) {
            throw new RegraNegocioException("A atividade deve ocorrer dentro do período do evento.");
        }
    }

    private void aplicar(Atividade a, AtividadeFormDTO f) {
        a.setTitulo(f.titulo().trim());
        a.setTipo(f.tipo());
        a.setMinistrante(f.ministrante().trim());
        a.setInicio(f.inicio());
        a.setFim(f.fim());
        a.setCargaHoraria(f.cargaHoraria());
        a.setVagas(f.vagas());
    }
}