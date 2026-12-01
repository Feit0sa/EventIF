package com.ifce.eventif.controller;

import com.ifce.eventif.service.CertificadoService;
import com.ifce.eventif.service.InscricaoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscricaoControllerTest {
    @Mock private InscricaoService inscricaoService;
    @Mock private CertificadoService certificadoService;
    @InjectMocks private InscricaoController controller;

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("participante@email.com", "senha"));
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveRealizarInscricaoNoEventoERedirecionar() {
        autenticar();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Referer", "http://localhost/eventos/1");
        RedirectAttributesModelMap atributos = new RedirectAttributesModelMap();

        String destino = controller.inscreverEvento(1L, request, atributos);

        assertEquals("redirect:/eventos/1", destino);
        assertEquals("Inscrição realizada com sucesso!", atributos.getFlashAttributes().get("sucesso"));
        verify(inscricaoService).inscreverEvento("participante@email.com", 1L);
    }

    @Test
    void deveCancelarInscricaoNaAtividade() {
        autenticar();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap atributos = new RedirectAttributesModelMap();

        String destino = controller.cancelarAtividade(10L, request, atributos);

        assertEquals("redirect:/perfil", destino);
        assertEquals("Inscrição na atividade cancelada.", atributos.getFlashAttributes().get("sucesso"));
        verify(inscricaoService).cancelarAtividade("participante@email.com", 10L);
    }

    @Test
    void deveRetornarPdfDoCertificado() {
        autenticar();
        byte[] pdf = "%PDF-teste".getBytes();
        when(certificadoService.gerar("participante@email.com", 1L)).thenReturn(pdf);

        var resposta = controller.certificado(1L);

        assertEquals(200, resposta.getStatusCode().value());
        assertEquals(pdf, resposta.getBody());
        assertEquals("application/pdf", resposta.getHeaders().getContentType().toString());
        verify(certificadoService).gerar("participante@email.com", 1L);
    }
}