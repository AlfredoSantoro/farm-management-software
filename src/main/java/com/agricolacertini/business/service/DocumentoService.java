package com.agricolacertini.business.service;

import com.agricolacertini.application.model.domain.*;
import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.business.util.Parser;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;

@Service
public class DocumentoService {

    private final OrdineService ordineService;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;
    private final TemplateEngine templateEngine;
    private final EntityManager entityManager;
    //    @Value("${azure.storage.container-name}")
//    private String containerName;
    @Value("${spring.application.debug}")
    private String debugMode;
    //private final BlobServiceClient blobServiceClient;

    @Autowired
    public DocumentoService(OrdineService ordineService,
                            Modello04Repository modello04Repository,
                            TemplateEngine templateEngine,
                            EntityManager entityManager,
                            //BlobServiceClient blobServiceClient,
                            SchedaVaccinazioneRepository schedaVaccinazioneRepository) {
        this.ordineService = ordineService;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
        this.templateEngine = templateEngine;
        this.entityManager = entityManager;
        //this.blobServiceClient = blobServiceClient;
    }

    @Transactional
    public DocumentiVenditaResult generaDocumentiVendita(DocumentoType type, Long ordineId) {

        // check ordine
        Ordine ordine = this.ordineService.findById(ordineId);

        DocumentiVenditaResult result = new DocumentiVenditaResult();

        if (type == DocumentoType.MODELLO4 || type == DocumentoType.ALL) {
            result.setModello04(this.generaSingoloDocumento(DocumentoType.MODELLO4, ordine));
        }
        if (type == DocumentoType.SCHEDAVACCINAZIONE || type == DocumentoType.ALL) {
            result.setSchedaVaccinazione(this.generaSingoloDocumento(DocumentoType.SCHEDAVACCINAZIONE, ordine));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public byte[] generaPdfModello4Esistente(Long ordineId) {
        // rigenera il pdf del modello04 a partire dai dati correnti gia' salvati (Modello04 + Modello4Riga),
        // senza creare o modificare alcun record: ad ogni chiamata riflette lo stato piu' recente sul db
        Modello04 modello4 = modello04Repository.findByOrdineId(ordineId)
                .orElseThrow(() -> new Modello4NotFoundException("Modello04 non trovato per l'ordine con id " + ordineId));

        Modello4DTO contextObject = this.getModello4DTO(modello4);
        return this.generaPdf(DocumentoType.MODELLO4, contextObject);
    }

    private byte[] generaSingoloDocumento(DocumentoType type, Ordine ordine) {

        // get info documento (nome file, url blob)
        DocumentoGenerationResult result = this.getInfoDocument(type, ordine.getId());

        Object contextObject;

        if (type == DocumentoType.MODELLO4) {
            // se il documento esiste gia' (es. rigenerazione in fase di update), non ne creo uno nuovo:
            // aggiorno solo il nome file mantenendo invariato il resto (es. progressivo, blobName)
            Modello04 m = modello04Repository.findByOrdineId(ordine.getId()).orElseGet(() -> {
                Modello04 nuovo = new Modello04();
                nuovo.setOrdine(ordine);
                nuovo.setBlobName(result.getBlobName());
                return nuovo;
            });
            m.setNomeFile(result.getNomeFile());
            var entity = modello04Repository.save(m);
            contextObject = this.getModello4DTO(entity);
        } else {
            // stessa logica di create/update anche per la scheda di vaccinazione
            SchedaVaccinazione s = schedaVaccinazioneRepository.findByOrdineId(ordine.getId()).orElseGet(() -> {
                SchedaVaccinazione nuova = new SchedaVaccinazione();
                nuova.setOrdine(ordine);
                nuova.setBlobName(result.getBlobName());
                return nuova;
            });
            s.setNomeFile(result.getNomeFile());
            var entity = schedaVaccinazioneRepository.save(s);
            contextObject = this.mapToSchedaVaccinazioneDto(ordine, entity.getId());
        }

        // genera documento pdf
        byte[] pdfContent = this.generaPdf(type, contextObject);

//        if (!Boolean.parseBoolean(debugMode)) {
//            this.uploadToAzure(ordineId, pdfContent);
//        }

        return pdfContent;
    }

//    private void uploadToAzure(Long ordineId, byte[] pdfContent) {
//        int year = LocalDate.now().getYear();     // 2026
//        int month = LocalDate.now().getMonthValue(); // 1..12
//        String blobName = String.format("%d/%02d/ordine-%d.pdf", year, month, ordineId); // 2026/02/ordine-123.pdf
//        if (!Boolean.parseBoolean(this.debugMode)) {
//            BlobClient blobClient = blobServiceClient
//                    .getBlobContainerClient(this.containerName)
//                    .getBlobClient(blobName);
//            blobClient.upload(BinaryData.fromBytes(pdfContent), true);
//        }
//    }

    private Modello4DTO getModello4DTO(Modello04 entity) {
        // il modello04 e' un dominio indipendente dall'ordine: header e righe vengono letti solo dall'entita'
        final Modello4DTO modello4 = new Modello4DTO();
        modello4.setSerie(5L);
        modello4.setProgressivo(entity.getProgressivo());
        modello4.setRiferimentoOrdine(entity.getOrdine().getId());
        modello4.setDataOrdine(entity.getDataDocumento() != null ? entity.getDataDocumento().toString() : null);
        modello4.setIndirizzoCliente(entity.getClienteIndirizzo());
        modello4.setNomeCompletoCliente(entity.getClienteNome() + " " + entity.getClienteCognome());
        modello4.setComuneCliente(entity.getClienteComune());
        modello4.setRigheAnimali(entity.getRighe()
                .stream()
                .map(riga -> Modello4RigheAnimaliDto
                        .builder()
                        .specie(riga.getSpecie())
                        .quantita(riga.getQuantita())
                        .codiceProvenienza(riga.getCodiciDiProvenienza())
                        .contenitori(riga.getContenitori())
                        .build())
                .toList());
        return modello4;
    }

    private DocumentoGenerationResult getInfoDocument(DocumentoType type, Long ordineId) {
        String fileName = type.name().toLowerCase() + "_ORDINE_" + ordineId + ".pdf";
        String blobName = "vendite/2026" + fileName;
        DocumentoGenerationResult result = new DocumentoGenerationResult();
        result.setNomeFile(fileName);
        result.setBlobName(blobName);
        return result;
    }

    private byte[] generaPdf(DocumentoType type, Object contextObject) {
        final String templateName = type == DocumentoType.MODELLO4 ? "modello4-pdf" : "schedavaccinazione-pdf";
        Context context = new Context(Locale.ITALY);

        if (DocumentoType.SCHEDAVACCINAZIONE.equals(type)) {
            context.setVariable("ordine", contextObject);
        } else {
            context.setVariable("modello4", contextObject);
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
                .add(dto.getScatole().stream().map(Scatole::getTotale).reduce(BigDecimal.ZERO, BigDecimal::add)).subtract(ordine.getSconto() != null ? ordine.getSconto() : BigDecimal.ZERO));
        dto.setSconto(ordine.getSconto() != null ? ordine.getSconto() : BigDecimal.ZERO);
        dto.setNumeroDocumento(numeroDocumento);
        return dto;
    }

//    public DocumentDto getDocumentiPerOrdine(Long ordineId) {
//        var modelloOpt = modello04Repository.findByOrdineId(ordineId);
//        var schedaOpt = schedaVaccinazioneRepository.findByOrdineId(ordineId);
//        DocumentDto documentDto = new DocumentDto();
//        if (!Boolean.parseBoolean(this.debugMode)) {
//            BlobContainerClient container = this.blobServiceClient.getBlobContainerClient(containerName);
//
//            modelloOpt.ifPresent(m -> {
//                BlobClient blobClient = container.getBlobClient(m.getBlobName());
//                documentDto.setModello4Pdf(blobClient.downloadContent().toBytes());
//            });
//
//            schedaOpt.ifPresent(s -> {
//                BlobClient blobClient = container.getBlobClient(s.getBlobName());
//                documentDto.setSchedaVaccinazionePdf(blobClient.downloadContent().toBytes());
//            });
//        }
//        return documentDto;
//    }
}

