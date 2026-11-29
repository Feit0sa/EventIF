package com.ifce.eventif.service;

import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.*;
import com.ifce.eventif.repository.InscricaoRepository;
import com.ifce.eventif.repository.UsuarioRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/** Gera o certificado em memória, sob demanda. Nada é gravado em disco ou no banco. */
@Service
public class CertificadoService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final Color BEGE = new Color(0xEA, 0xE2, 0xD3);
    private static final Color VERDE = new Color(0x2F, 0x9E, 0x41);
    private static final Color VERMELHO = new Color(0xCD, 0x19, 0x1E);

    private final UsuarioRepository usuarioRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;

    public CertificadoService(UsuarioRepository usuarioRepository,
                              InscricaoRepository inscricaoRepository,
                              EventoService eventoService) {
        this.usuarioRepository = usuarioRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.eventoService = eventoService;
    }

    @Transactional(readOnly = true)
    public byte[] gerar(String email, Long eventoId) {
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        Evento ev = eventoService.buscar(eventoId);

        // RN07
        if (ev.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só fica disponível após o encerramento do evento.");
        }
        List<Atividade> cumpridas = inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId).stream()
                .filter(Inscricao::isPresente)
                .map(Inscricao::getAtividade)
                .sorted(Comparator.comparing(Atividade::getInicio))
                .toList();
        if (cumpridas.isEmpty()) {
            throw new RegraNegocioException("Você não possui presença confirmada em nenhuma atividade deste evento.");
        }
        int horas = cumpridas.stream().mapToInt(Atividade::getCargaHoraria).sum();
        return montarPdf(u, ev, cumpridas, horas);
    }

    private byte[] montarPdf(Usuario u, Evento ev, List<Atividade> atividades, int horas) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4.rotate(), 60, 60, 60, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new PdfPageEventHelper() {
                @Override
                public void onStartPage(PdfWriter w, Document d) {
                    PdfContentByte cb = w.getDirectContentUnder();
                    Rectangle r = d.getPageSize();
                    cb.setColorFill(BEGE);
                    cb.rectangle(0, 0, r.getWidth(), r.getHeight());
                    cb.fill();
                    cb.setColorStroke(VERDE);
                    cb.setLineWidth(6);
                    cb.rectangle(20, 20, r.getWidth() - 40, r.getHeight() - 40);
                    cb.stroke();
                }
            });
            doc.open();

            Font titulo = new Font(Font.HELVETICA, 30, Font.BOLD, VERDE);
            Font texto = new Font(Font.HELVETICA, 14, Font.NORMAL, Color.DARK_GRAY);
            Font nome = new Font(Font.HELVETICA, 26, Font.BOLD, VERMELHO);
            Font destaque = new Font(Font.HELVETICA, 18, Font.BOLD, Color.DARK_GRAY);
            Font pequeno = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.DARK_GRAY);

            doc.add(centro("CERTIFICADO DE PARTICIPAÇÃO", titulo, 20));
            doc.add(centro("Certificamos que", texto, 10));
            doc.add(centro(u.getNome(), nome, 10));
            doc.add(centro("participou do evento", texto, 6));
            doc.add(centro(ev.getTitulo(), destaque, 6));
            doc.add(centro("realizado de " + ev.getDataInicio().format(DATA) + " a " + ev.getDataFim().format(DATA)
                    + ", organizado por " + ev.getOrganizador().getNome() + ".", texto, 14));
            doc.add(centro("Carga horária total cumprida: " + horas + " hora(s), nas atividades:", texto, 6));
            for (Atividade a : atividades) {
                doc.add(centro("• " + a.getTitulo() + " (" + a.getTipo().getRotulo() + ") – "
                        + a.getCargaHoraria() + " h", pequeno, 2));
            }
            doc.add(centro("Emitido em " + LocalDateTime.now().format(DATA_HORA), pequeno, 0));
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar o certificado.", e);
        }
    }

    private Paragraph centro(String texto, Font fonte, float espacoDepois) {
        Paragraph p = new Paragraph(texto, fonte);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(espacoDepois);
        return p;
    }
}