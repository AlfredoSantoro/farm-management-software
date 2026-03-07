package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.business.service.DocumentoService;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/documenti")
public class DocumentoRestController {

    private final DocumentoService documentoService;
    private final OrdineRepository ordineRepository;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;

    @Autowired
    public DocumentoRestController(DocumentoService documentoService,
                               OrdineRepository ordineRepository,
                               Modello04Repository modello04Repository,
                               SchedaVaccinazioneRepository schedaVaccinazioneRepository) {
        this.documentoService = documentoService;
        this.ordineRepository = ordineRepository;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
    }

    @PostMapping("/{type}")
    public ResponseEntity<Void> generaDocumento(
            @PathVariable DocumentoType type,
            @RequestParam("ordineId") Long ordineId) {

        Ordine ordine = ordineRepository.findById(ordineId)
                .orElseThrow(() -> new RuntimeException("Ordine non trovato"));

        DocumentoGenerationResult res = documentoService.generaDocumento(type, ordine);

        if (type == DocumentoType.MODELLO04) {
            Modello04 m = new Modello04();
            m.setOrdine(ordine);
            m.setNomeFile(res.getNomeFile());
            m.setBlobUrl(res.getBlobUrl());
            modello04Repository.save(m);
        } else {
            SchedaVaccinazione s = new SchedaVaccinazione();
            s.setOrdine(ordine);
            s.setNomeFile(res.getNomeFile());
            s.setBlobUrl(res.getBlobUrl());
            schedaVaccinazioneRepository.save(s);
        }

        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{ordineId}")
    public ResponseEntity<?> getDocumentiPerOrdine(@PathVariable Long ordineId) {
        // per ora restituisco solo metadati
        var modelloOpt = modello04Repository.findByOrdineId(ordineId);
        var schedaOpt = schedaVaccinazioneRepository.findByOrdineId(ordineId);

        if (modelloOpt.isEmpty() && schedaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        record DocumentoDto(String type, String nomeFile, String blobUrl) {}
        var list = new java.util.ArrayList<DocumentoDto>();
        modelloOpt.ifPresent(m ->
                list.add(new DocumentoDto("MODELLO04", m.getNomeFile(), m.getBlobUrl())));
        schedaOpt.ifPresent(s ->
                list.add(new DocumentoDto("SCHEDA_VACCINAZIONE", s.getNomeFile(), s.getBlobUrl())));

        return ResponseEntity.ok(list);
    }
}

