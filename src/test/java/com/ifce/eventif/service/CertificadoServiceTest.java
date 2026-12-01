package com.ifce.eventif.service;

import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.InscricaoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificadoServiceTest {
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private InscricaoRepository inscricaoRepository;
    @Mock private EventoService eventoService;
    @InjectMocks private CertificadoService service;

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNome("Participante Teste");
        u.setEmail("participante@email.com");
        return u;
    }

    private Evento evento(StatusEvento status) {
        Usuario organizador = new Usuario();
        organizador.setNome("Organizador Teste");
        Evento e = new Evento();
        e.setId(2L);
        e.setTitulo("Evento de Teste");
        e.setStatus(status);
        e.setDataInicio(LocalDateTime.now().minusDays(2));
        e.setDataFim(LocalDateTime.now().minusDays(1));
        e.setOrganizador(organizador);
        return e;
    }

    private Inscricao inscricaoComPresenca() {
        Atividade atividade = new Atividade();
        atividade.setTitulo("Palestra de Teste");
        atividade.setTipo(TipoAtividade.PALESTRA);
        atividade.setCargaHoraria(2);
        atividade.setInicio(LocalDateTime.now().minusDays(2));
        Inscricao inscricao = new Inscricao();
        inscricao.setPresente(true);
        inscricao.setAtividade(atividade);
        return inscricao;
    }

    @Test
    void deveGerarPdfQuandoEventoEncerradoEHaPresenca() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(eventoService.buscar(2L)).thenReturn(evento(StatusEvento.ENCERRADO));
        when(inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(1L, 2L))
                .thenReturn(List.of(inscricaoComPresenca()));

        byte[] pdf = service.gerar(usuario.getEmail(), 2L);

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        assertTrue(new String(pdf, 0, 4).startsWith("%PDF"));
    }

    @Test
    void naoDeveGerarCertificadoAntesDoEncerramento() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(eventoService.buscar(2L)).thenReturn(evento(StatusEvento.PUBLICADO));

        assertThrows(RegraNegocioException.class, () -> service.gerar(usuario.getEmail(), 2L));
        verify(inscricaoRepository, never()).findByUsuarioIdAndAtividadeEventoId(anyLong(), anyLong());
    }

    @Test
    void naoDeveGerarCertificadoSemPresencaConfirmada() {
        Usuario usuario = usuario();
        Inscricao inscricao = inscricaoComPresenca();
        inscricao.setPresente(false);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(eventoService.buscar(2L)).thenReturn(evento(StatusEvento.ENCERRADO));
        when(inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(1L, 2L)).thenReturn(List.of(inscricao));

        assertThrows(RegraNegocioException.class, () -> service.gerar(usuario.getEmail(), 2L));
    }

    @Test
    void naoDeveGerarCertificadoParaUsuarioInexistente() {
        when(usuarioRepository.findByEmail("inexistente@email.com")).thenReturn(Optional.empty());

        assertThrows(RegraNegocioException.class, () -> service.gerar("inexistente@email.com", 2L));
        verify(eventoService, never()).buscar(anyLong());
    }
}