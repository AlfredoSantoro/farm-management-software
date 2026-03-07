package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.application.model.domain.VenditaType;
import com.agricolacertini.business.mapper.OrdineMapper;
import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.DettaglioOrdineRepository;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.DoubleAdder;

@Service
public class OrdineService {

    private final OrdineRepository ordineRepository;
    private final DettaglioOrdineRepository dettaglioOrdineRepository;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;
    private final OrdineMapper ordineMapper;
    private final DocumentoService documentoService;
    private final ClientService clientService;

    @Autowired
    public OrdineService(OrdineRepository ordineRepository,
                         DettaglioOrdineRepository dettaglioOrdineRepository,
                         Modello04Repository modello04Repository,
                         SchedaVaccinazioneRepository schedaVaccinazioneRepository,
                         OrdineMapper ordineMapper,
                         ClientService clientService,
                         DocumentoService documentoService) {
        this.ordineRepository = ordineRepository;
        this.dettaglioOrdineRepository = dettaglioOrdineRepository;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
        this.ordineMapper = ordineMapper;
        this.documentoService = documentoService;
        this.clientService = clientService;
    }

    @Transactional
    public OrdineResponse createOrdine(OrdineCreateRequest request, boolean generaDocumenti) {

        final Optional<Cliente> cliente = this.clientService.findById(request.getIdCliente());
        if (cliente.isEmpty() || request.getData() == null || request.getDettagli().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dati ordine non validi: cliente, data e dettagli sono obbligatori");
        }

        final DoubleAdder totaleOrdine = new DoubleAdder(); // calcolo totale da dettagli
        totaleOrdine.add(0.0);

        request
                .getDettagli()
                .stream()
                .filter(d -> d.getPrezzoUnitario() != null)
                .forEach(d ->
                        totaleOrdine.add(d.getVenditaType().equals(VenditaType.VENDITA_AL_KG)
                                ? d.getPrezzoUnitario() * d.getPeso() : d.getPrezzoUnitario() * d.getQuantita()));

        var ordine = ordineMapper.toEntity(request);
        ordine.setId(null);
        ordine.setCliente(cliente.get());
        ordine.setTotale(totaleOrdine.doubleValue());
        ordine = ordineRepository.save(ordine);

        // dettagli
        for (DettaglioOrdineRequest detDto : request.getDettagli()) {
            DettaglioOrdine det = ordineMapper.toDettaglioEntity(detDto);
            det.setOrdine(ordine);
            det.setId(null);
            dettaglioOrdineRepository.save(det);
        }
        List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdineId(ordine.getId());

        Modello04 modello04 = null;
        SchedaVaccinazione scheda = null;

        if (generaDocumenti) {
            modello04 = creaModello04(ordine);
            scheda = creaSchedaVaccinazione(ordine);
        }

        return ordineMapper.toOrdineResponse(ordine, dettagli, modello04, scheda);
    }

    @Transactional
    public OrdineResponse updateOrdine(Long id, OrdineUpdateRequest request, boolean generaDocumenti) {
        Ordine ordine = ordineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato"));

        ordineMapper.updateOrdineFromDto(request, ordine);
        ordine.setStato("COMPLETATO");
        ordine = ordineRepository.save(ordine);

        // gestione dettagli: per semplicità, sostituisco tutto
        List<DettaglioOrdine> existing = dettaglioOrdineRepository.findByOrdineId(id);
        dettaglioOrdineRepository.deleteAll(existing);

        for (DettaglioOrdineRequest detDto : request.getDettagli()) {
            DettaglioOrdine det = ordineMapper.toDettaglioEntity(detDto);
            det.setOrdine(ordine);
            dettaglioOrdineRepository.save(det);
        }
        List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdineId(id);

        Modello04 modello04 = modello04Repository.findByOrdineId(id).orElse(null);
        SchedaVaccinazione scheda = schedaVaccinazioneRepository.findByOrdineId(id).orElse(null);

        if (generaDocumenti) {
            // rigenero / sovrascrivo info documenti
            modello04 = creaModello04(ordine);
            scheda = creaSchedaVaccinazione(ordine);
        }

        return ordineMapper.toOrdineResponse(ordine, dettagli, modello04, scheda);
    }

    @Transactional(readOnly = true)
    public OrdineResponse getOrdine(Long id) {
        Ordine ordine = ordineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato"));

        List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdineId(id);
        Modello04 modello04 = modello04Repository.findByOrdineId(id).orElse(null);
        SchedaVaccinazione scheda = schedaVaccinazioneRepository.findByOrdineId(id).orElse(null);

        return ordineMapper.toOrdineResponse(ordine, dettagli, modello04, scheda);
    }

    @Transactional(readOnly = true)
    public Page<OrdineListItemResponse> listOrdini(Pageable pageable) {
        Page<Ordine> page = ordineRepository.findAll(pageable);

        return page.map(o -> {
            Modello04 m = modello04Repository.findByOrdineId(o.getId()).orElse(null);
            SchedaVaccinazione s = schedaVaccinazioneRepository.findByOrdineId(o.getId()).orElse(null);
            return ordineMapper.toOrdineListItem(o, m, s);
        });
    }

    private Modello04 creaModello04(Ordine ordine) {
        DocumentoGenerationResult res = documentoService.generaDocumento(DocumentoType.MODELLO04, ordine);
        Modello04 m = modello04Repository.findByOrdineId(ordine.getId()).orElse(new Modello04());
        m.setOrdine(ordine);
        m.setNomeFile(res.getNomeFile());
        m.setBlobUrl(res.getBlobUrl());
        return modello04Repository.save(m);
    }

    private SchedaVaccinazione creaSchedaVaccinazione(Ordine ordine) {
        DocumentoGenerationResult res = documentoService.generaDocumento(DocumentoType.SCHEDA_VACCINAZIONE, ordine);
        SchedaVaccinazione s = schedaVaccinazioneRepository.findByOrdineId(ordine.getId())
                .orElse(new SchedaVaccinazione());
        s.setOrdine(ordine);
        s.setNomeFile(res.getNomeFile());
        s.setBlobUrl(res.getBlobUrl());
        return schedaVaccinazioneRepository.save(s);
    }
}

