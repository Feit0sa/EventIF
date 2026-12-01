package com.ifce.eventif.service;

import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscricaoServiceTest {
    @Mock private InscricaoRepository inscricaoRepository;
    @Mock private AtividadeRepository atividadeRepository;
    @Mock private EventoRepository eventoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ListaEsperaRepository listaEsperaRepository;
    @Mock private EventoService eventoService;
    @Mock private AtividadeService atividadeService;
    @InjectMocks private InscricaoService service;

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setEmail("participante@email.com");
        return u;
    }

    private Atividade atividade(StatusEvento status, int vagas) {
        Evento evento = new Evento();
        evento.setStatus(status);
        Atividade atividade = new Atividade();
        atividade.setId(10L);
        atividade.setTitulo("Palestra");
        atividade.setInicio(LocalDateTime.now().plusDays(1));
        atividade.setFim(LocalDateTime.now().plusDays(1).plusHours(1));
        atividade.setVagas(vagas);
        atividade.setEvento(evento);
        return atividade;
    }

    @Test
    void deveInscreverParticipanteEmAtividadeDisponivel() {
        Usuario usuario = usuario();
        Atividade atividade = atividade(StatusEvento.PUBLICADO, 30);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(atividadeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(false);
        when(inscricaoRepository.existeInscricaoEmHorarioSobreposto(anyLong(), any(), any())).thenReturn(false);
        when(inscricaoRepository.countByAtividadeId(10L)).thenReturn(0L);

        service.inscreverAtividade(usuario.getEmail(), 10L);

        verify(inscricaoRepository).save(argThat(i -> i.getUsuario() == usuario && i.getAtividade() == atividade && !i.isPresente()));
    }

    @Test
    void naoDevePermitirInscricaoDuplicada() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(atividadeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(atividade(StatusEvento.PUBLICADO, 30)));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.inscreverAtividade(usuario.getEmail(), 10L));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void deveAdicionarParticipanteNaListaDeEsperaQuandoNaoHaVagas() {
        Usuario usuario = usuario();
        Atividade atividade = atividade(StatusEvento.PUBLICADO, 1);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(atividadeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(false);
        when(listaEsperaRepository.existsByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(false);
        when(inscricaoRepository.existeInscricaoEmHorarioSobreposto(anyLong(), any(), any())).thenReturn(false);
        when(inscricaoRepository.countByAtividadeId(10L)).thenReturn(1L);

        assertTrue(service.inscreverAtividade(usuario.getEmail(), 10L));
        verify(listaEsperaRepository).save(argThat(l -> l.getUsuario() == usuario && l.getAtividade() == atividade));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void devePromoverPrimeiroDaFilaQuandoUmaInscricaoForCancelada() {
        Usuario usuarioCancelando = usuario();
        Usuario proximo = new Usuario();
        proximo.setId(2L);
        Atividade atividade = atividade(StatusEvento.PUBLICADO, 1);
        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuarioCancelando);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(LocalDateTime.now());
        ListaEspera entrada = new ListaEspera();
        entrada.setUsuario(proximo);
        entrada.setAtividade(atividade);
        entrada.setDataHora(LocalDateTime.now().minusMinutes(1));
        atividade.getInscricoes().add(inscricao);

        when(usuarioRepository.findByEmail(usuarioCancelando.getEmail())).thenReturn(Optional.of(usuarioCancelando));
        when(atividadeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.findByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(Optional.of(inscricao));
        when(inscricaoRepository.countByAtividadeId(10L)).thenReturn(0L);
        when(listaEsperaRepository.findFirstByAtividadeIdOrderByDataHoraAscIdAsc(10L)).thenReturn(Optional.of(entrada), Optional.empty());
        when(inscricaoRepository.existeInscricaoEmHorarioSobreposto(2L, atividade.getInicio(), atividade.getFim())).thenReturn(false);

        service.cancelarAtividade(usuarioCancelando.getEmail(), 10L);

        verify(inscricaoRepository).delete(inscricao);
        verify(listaEsperaRepository).delete(entrada);
        verify(inscricaoRepository).save(argThat(i -> i.getUsuario() == proximo && i.getAtividade() == atividade));
    }

    @Test
    void naoDevePermitirInscricaoEmEventoNaoPublicado() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(atividadeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(atividade(StatusEvento.RASCUNHO, 30)));

        assertThrows(RegraNegocioException.class, () -> service.inscreverAtividade(usuario.getEmail(), 10L));
        verify(inscricaoRepository, never()).save(any());
    }
}