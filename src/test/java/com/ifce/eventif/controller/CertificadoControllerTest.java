package com.ifce.eventif.controller;

import com.ifce.eventif.dto.CertificadoViewDTO;
import com.ifce.eventif.service.CertificadoConsultaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ExtendedModelMap;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificadoControllerTest {
    @Mock private CertificadoConsultaService certificadoService;
    @InjectMocks private CertificadoController controller;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveExibirCertificadoDoParticipanteAutenticado() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("participante@email.com", "senha"));
        CertificadoViewDTO certificado = new CertificadoViewDTO(
                "Participante Teste", "Evento Teste", "Organizador Teste",
                null, null, List.of(), 2);
        when(certificadoService.consultar("participante@email.com", 5L)).thenReturn(certificado);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.visualizar(5L, model);

        assertEquals("certificado", view);
        assertSame(certificado, model.get("certificado"));
        assertEquals(5L, model.get("eventoId"));
        verify(certificadoService).consultar("participante@email.com", 5L);
    }
}