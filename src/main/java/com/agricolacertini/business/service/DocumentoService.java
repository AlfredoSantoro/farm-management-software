package com.agricolacertini.business.service;


import com.agricolacertini.application.model.domain.DocumentDto;
import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentoService {

    private final OrdineRepository ordineRepository;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;

    @Autowired
    public DocumentoService(OrdineRepository ordineRepository,
                            Modello04Repository modello04Repository,
                            SchedaVaccinazioneRepository schedaVaccinazioneRepository) {
        this.ordineRepository = ordineRepository;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
    }

    // stub: qui un domani chiamerai il microservizio esterno e Blob Storage
    @Transactional
    public DocumentoGenerationResult generaDocumento(DocumentoType type, Long ordineId) {

        var ordine = ordineRepository.findById(ordineId)
                .orElseThrow(() -> new RuntimeException("Ordine non trovato"));

        // MOCK: nome file fittizio + URL fittizio Blob
        String nome = type.name() + "_ORDINE_" + ordine.getId() + ".pdf";
        String url = "https://blob.example.com/container/" + nome;
        DocumentoGenerationResult result = new DocumentoGenerationResult();
        result.setNomeFile(nome);
        result.setBlobUrl(url);

        if (type == DocumentoType.MODELLO04) {
            Modello04 m = new Modello04();
            m.setOrdine(ordine);
            m.setNomeFile(result.getNomeFile());
            m.setBlobUrl(result.getBlobUrl());
            modello04Repository.save(m);
        } else {
            SchedaVaccinazione s = new SchedaVaccinazione();
            s.setOrdine(ordine);
            s.setNomeFile(result.getNomeFile());
            s.setBlobUrl(result.getBlobUrl());
            schedaVaccinazioneRepository.save(s);
        }

        return result;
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

