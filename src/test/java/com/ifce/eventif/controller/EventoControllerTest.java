package com.ifce.eventif.controller;

import com.ifce.eventif.dto.DetalhesEventoDTO;
import com.ifce.eventif.model.Evento;
import com.ifce.eventif.service.EventoConsultaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ExtendedModelMap;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoControllerTest {
    @Mock private EventoConsultaService consultaService;
    @InjectMocks private EventoController controller;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveExibirDetalhesDoEvento() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("participante@email.com", "senha"));
        Evento evento = new Evento();
        evento.setId(1L);
        DetalhesEventoDTO detalhes = new DetalhesEventoDTO(evento, false, Set.of(10L), Set.of(20L), false, true);
        when(consultaService.detalhar(1L, "participante@email.com")).thenReturn(detalhes);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.detalhes(1L, model);

        assertEquals("evento/detalhes", view);
        assertSame(evento, model.get("evento"));
        assertEquals(false, model.get("dono"));
        assertEquals(Set.of(10L), model.get("atividadesInscritas"));
        assertEquals(Set.of(20L), model.get("atividadesNaListaDeEspera"));
        assertEquals(false, model.get("eventoInscrito"));
        assertEquals(true, model.get("eventoCompleto"));
        verify(consultaService).detalhar(1L, "participante@email.com");
    }
}