package com.agricolacertini.business.service;


import com.agricolacertini.application.model.domain.*;
import com.agricolacertini.business.util.Parser;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DocumentoService {

    private final OrdineService ordineService;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;
    private final TemplateEngine templateEngine;

    @Autowired
    public DocumentoService(OrdineService ordineService,
                            Modello04Repository modello04Repository,
                            TemplateEngine templateEngine,
                            SchedaVaccinazioneRepository schedaVaccinazioneRepository) {
        this.ordineService = ordineService;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
        this.templateEngine = templateEngine;
    }

    @Transactional
    public byte[] generaDocumento(DocumentoType type, Long ordineId) {

        // check ordine
        Ordine ordine = this.ordineService.findById(ordineId);

        // check se i documenti esistono già per l'ordine, se sì throw exception TODO

        // get info documento (nome file, url blob)
        DocumentoGenerationResult result = this.getInfoDocument(type, ordineId);

        Long numeroDocumento;

        // salva info documento su db
        if (type == DocumentoType.MODELLO04) {
            Modello04 m = new Modello04();
            m.setOrdine(ordine);
            m.setNomeFile(result.getNomeFile());
            m.setBlobUrl(result.getBlobUrl());
            var entity = modello04Repository.save(m);
            numeroDocumento = entity.getId();
        } else {
            SchedaVaccinazione s = new SchedaVaccinazione();
            s.setOrdine(ordine);
            s.setNomeFile(result.getNomeFile());
            s.setBlobUrl(result.getBlobUrl());
            var entity = schedaVaccinazioneRepository.save(s);
            numeroDocumento = entity.getId();
        }

        // genera documento pdf
        byte[] pdfContent = this.generaPdf(ordine, numeroDocumento, type);

        // salva pdfContent su blob storage TODO

        return pdfContent;
    }

    private DocumentoGenerationResult getInfoDocument(DocumentoType type, Long ordineId) {
        String fileName = type.name().toLowerCase() + "_ORDINE_" + ordineId + ".pdf";
        String fileUrl = "https://blob.example.com/container/" + fileName;
        DocumentoGenerationResult result = new DocumentoGenerationResult();
        result.setNomeFile(fileName);
        result.setBlobUrl(fileUrl);
        return result;
    }

    private byte[] generaPdf(Ordine ordine, Long numeroDocumento, DocumentoType type) {
        final String templateName = type == DocumentoType.MODELLO04 ? "modello4-pdf" : "schedavaccinazione-pdf";
        Context context = new Context(Locale.ITALY);

        if (DocumentoType.SCHEDAVACCINAZIONE.equals(type)) {
            final SchedaVaccinazioneDto schedaVaccinazioneDto = this.mapToSchedaVaccinazioneDto(ordine, numeroDocumento);
            context.setVariable("ordine", schedaVaccinazioneDto);
        } else {
            final Modello4DTO modello4 = new Modello4DTO();
            modello4.setProgressivo(numeroDocumento);
            modello4.setRigheAnimali(ordine.getDettagli()
                    .stream()
                    .map(dettaglioOrdine -> Modello4RigheAnimaliDto
                            .builder()
                            .quantita(dettaglioOrdine.getQuantita())
                            .codiceProvenienza(dettaglioOrdine.getLotto().getFornitore().getCodiceProvenienza())
                            .build())
                    .toList());
            context.setVariable("modello4", modello4);
        }


        String html = this.templateEngine.process(templateName, context);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(baos);
            builder.run();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Errore generazione PDF ordine", e);
        }
    }

    private SchedaVaccinazioneDto mapToSchedaVaccinazioneDto(Ordine ordine, Long numeroDocumento) {
        SchedaVaccinazioneDto dto = new SchedaVaccinazioneDto();
        dto.setClienteNomeCompleto(ordine.getCliente().getNome() + " " + ordine.getCliente().getCognome());
        dto.setClienteIndirizzo(ordine.getCliente().getIndirizzo());
        dto.setClienteComune(ordine.getCliente().getComune());
        dto.setClienteProvincia(ordine.getCliente().getProvincia());
        dto.setClienteTelefono(ordine.getCliente().getTelefono());
        dto.setDataAcquisto(ordine.getData().toString());
        dto.setDettagli(ordine.
                getDettagli()
                .stream()
                .map(dettaglioOrdine -> SchedaVaccinazioneDettagliDto
                        .builder()
                        .quantita(dettaglioOrdine.getQuantita())
                        .coloreAnimale(dettaglioOrdine.getLotto().getAnimale().getColore())
                        .razzaAnimale(dettaglioOrdine.getLotto().getAnimale().getRazza())
                        .dataNascita(dettaglioOrdine.getLotto().getDataDiNascita().toString())
                        .nomeLocale(dettaglioOrdine.getLotto().getLocale().getNome())
                        .codiceProvenienza(dettaglioOrdine.getLotto().getFornitore().getCodiceProvenienza())
                        .prezzo(dettaglioOrdine.getPrezzoUnitario())
                        .peso(dettaglioOrdine.getPeso())
                        .totaleRiga(dettaglioOrdine.getPrezzoUnitario()
                                .multiply(dettaglioOrdine.getPeso() != null ? dettaglioOrdine.getPeso() : BigDecimal.valueOf(dettaglioOrdine.getQuantita())))
                        .build())
                .toList());
        dto.setTotaleSpesaAnimali(dto.getDettagli().stream().map(SchedaVaccinazioneDettagliDto::getTotaleRiga).reduce(BigDecimal.ZERO, BigDecimal::add));
        dto.setMangimi(Parser.parseNoteMangime(ordine.getNoteMangime()));
        dto.setScatole(Parser.parseNoteScatole(ordine.getNoteScatole()));
        dto.setTotaleOrdine(dto.getTotaleSpesaAnimali().add(dto.getMangimi().stream().map(Mangime::getTotale).reduce(BigDecimal.ZERO, BigDecimal::add))
                .add(dto.getScatole().stream().map(Scatole::getTotale).reduce(BigDecimal.ZERO, BigDecimal::add)));
        dto.setNumeroDocumento(numeroDocumento);
        return dto;
    }

    public List<DocumentDto> getDocumentiPerOrdine(Long ordineId) {
        var modelloOpt = modello04Repository.findByOrdineId(ordineId);
        var schedaOpt = schedaVaccinazioneRepository.findByOrdineId(ordineId);

        if (modelloOpt.isEmpty() && schedaOpt.isEmpty()) {
            throw new RuntimeException("Nessun documento trovato per l'ordine id: " + ordineId);
        }

        List<DocumentDto> list = new ArrayList<>();
        modelloOpt.ifPresent(m ->
                list.add(new DocumentDto("MODELLO04", m.getNomeFile(), m.getBlobUrl())));
        schedaOpt.ifPresent(s ->
                list.add(new DocumentDto("SCHEDA_VACCINAZIONE", s.getNomeFile(), s.getBlobUrl())));

        return list;
    }
}

