package com.ifce.eventif.service;

import com.ifce.eventif.dto.EventoFormDTO;
import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.EventoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {
    @Mock private EventoRepository eventoRepository;
    @Mock private CategoriaService categoriaService;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private EventoService service;

    private Evento evento(StatusEvento status, boolean comAtividades) {
        Usuario organizador = new Usuario();
        organizador.setEmail("organizador@email.com");
        Evento evento = new Evento();
        evento.setId(1L);
        evento.setOrganizador(organizador);
        evento.setStatus(status);
        evento.setAtividades(comAtividades ? new ArrayList<>(java.util.List.of(new Atividade())) : new ArrayList<>());
        return evento;
    }

    @Test
    void devePublicarEventoEmRascunhoComAtividades() {
        Evento evento = evento(StatusEvento.RASCUNHO, true);
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        service.publicar(1L, "organizador@email.com");

        assertEquals(StatusEvento.PUBLICADO, evento.getStatus());
    }

    @Test
    void naoDevePublicarEventoSemAtividades() {
        Evento evento = evento(StatusEvento.RASCUNHO, false);
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        assertThrows(RegraNegocioException.class, () -> service.publicar(1L, "organizador@email.com"));
        assertEquals(StatusEvento.RASCUNHO, evento.getStatus());
    }

    @Test
    void naoDevePublicarEventoQueNaoEstejaEmRascunho() {
        Evento evento = evento(StatusEvento.PUBLICADO, true);
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        assertThrows(RegraNegocioException.class, () -> service.publicar(1L, "organizador@email.com"));
    }

    @Test
    void naoDevePermitirAlteracaoPorOutroOrganizador() {
        Evento evento = evento(StatusEvento.RASCUNHO, true);
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> service.buscarDoOrganizador(1L, "outro@email.com"));
    }

    @Test
    void naoDeveCriarEventoComDataFinalAnteriorAInicial() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        EventoFormDTO form = new EventoFormDTO("Evento", "Descrição", "Local", 1L, inicio, inicio.minusDays(1));

        assertThrows(RegraNegocioException.class, () -> service.criar(form, "organizador@email.com"));
        verify(eventoRepository, never()).save(any());
    }
}