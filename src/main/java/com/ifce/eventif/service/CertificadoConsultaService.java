package com.ifce.eventif.service;

import com.ifce.eventif.dto.AtividadeCertificadoDTO;
import com.ifce.eventif.dto.CertificadoViewDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.Inscricao;
import com.ifce.eventif.model.StatusEvento;
import com.ifce.eventif.model.Usuario;
import com.ifce.eventif.repository.InscricaoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class CertificadoConsultaService {

    private final UsuarioRepository usuarioRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;

    public CertificadoConsultaService(
            UsuarioRepository usuarioRepository,
            InscricaoRepository inscricaoRepository,
            EventoService eventoService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.eventoService = eventoService;
    }

    @Transactional(readOnly = true)
    public CertificadoViewDTO consultar(String email, Long eventoId) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        Evento evento = eventoService.buscar(eventoId);

        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só fica disponível após o encerramento do evento.");
        }

        List<Inscricao> inscricoes = inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoId(usuario.getId(), eventoId);

        List<AtividadeCertificadoDTO> atividades = inscricoes.stream()
                .filter(Inscricao::isPresente)
                .map(i -> new AtividadeCertificadoDTO(
                        i.getAtividade().getTitulo(),
                        i.getAtividade().getTipo().getRotulo(),
                        i.getAtividade().getCargaHoraria()
                ))
                .sorted(Comparator.comparing(AtividadeCertificadoDTO::titulo))
                .toList();

        if (atividades.isEmpty()) {
            throw new RegraNegocioException("Você não possui presença confirmada em nenhuma atividade deste evento.");
        }

        int cargaHoraria = atividades.stream()
                .mapToInt(AtividadeCertificadoDTO::cargaHoraria)
                .sum();

        return new CertificadoViewDTO(
                usuario.getNome(),
                evento.getTitulo(),
                evento.getOrganizador().getNome(),
                evento.getDataInicio(),
                evento.getDataFim(),
                atividades,
                cargaHoraria
        );
    }
}