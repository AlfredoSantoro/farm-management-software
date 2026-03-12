package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.application.model.domain.OrdineType;
import com.agricolacertini.application.model.domain.VenditaType;
import com.agricolacertini.business.mapper.OrdineMapper;
import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.DettaglioOrdineRepository;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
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
    private final LottoService lottoService;

    @Autowired
    public OrdineService(OrdineRepository ordineRepository,
                         DettaglioOrdineRepository dettaglioOrdineRepository,
                         Modello04Repository modello04Repository,
                         SchedaVaccinazioneRepository schedaVaccinazioneRepository,
                         OrdineMapper ordineMapper,
                         ClientService clientService,
                         LottoService lottoService,
                         DocumentoService documentoService) {
        this.ordineRepository = ordineRepository;
        this.dettaglioOrdineRepository = dettaglioOrdineRepository;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
        this.ordineMapper = ordineMapper;
        this.documentoService = documentoService;
        this.clientService = clientService;
        this.lottoService = lottoService;
    }

    @Transactional
    public OrdineResponse createOrdine(OrdineCreateRequest request, boolean generaDocumenti) {
        Modello04 modello04 = null;
        SchedaVaccinazione scheda = null;

        final Cliente cliente = getCliente(request.getIdCliente());
        final DoubleAdder totaleOrdine = new DoubleAdder(); // calcolo totale da dettagli
        totaleOrdine.add(0.0);
        var ordine = ordineMapper.toEntity(request);
        ordine.setId(null);
        ordine.setCliente(cliente);

        final List<Lotto> lottiToUpdate = new ArrayList<>();

        // dettagli
        this.manageLotti(request.getDettagli(), ordine, lottiToUpdate, totaleOrdine);

        ordine.setTotale(totaleOrdine.doubleValue());

        // aggiorno quantità lotti in un'unica operazione batch
        this.lottoService.updateAll(lottiToUpdate);
        this.ordineRepository.save(ordine);

        if (ordine.getStato().equals(OrdineType.VENDUTO) && generaDocumenti) {
            modello04 = creaModello04(ordine);
            scheda = creaSchedaVaccinazione(ordine);
        }

        return ordineMapper.toOrdineResponse(ordine, ordine.getDettagli(), modello04, scheda);
    }

    @Transactional
    public OrdineResponse updateOrdine(Long id, OrdineUpdateRequest request, boolean generaDocumenti) {

        Ordine ordine = ordineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato"));

        Cliente cliente = getCliente(request.getIdCliente());
        ordine.setCliente(cliente);

        final DoubleAdder totaleOrdine = new DoubleAdder(); // calcolo totale da dettagli
        totaleOrdine.add(0.0);

        ordineMapper.updateOrdineFromDto(request, ordine);
        ordine.removeDettagliAndUpdateLottoQnt();

        final List<Lotto> lottiToUpdate = new ArrayList<>();
        manageLotti(request.getDettagli(), ordine, lottiToUpdate, totaleOrdine);
        ordine.setTotale(totaleOrdine.doubleValue());

        Modello04 modello04 = modello04Repository.findByOrdineId(id).orElse(null);
        SchedaVaccinazione scheda = schedaVaccinazioneRepository.findByOrdineId(id).orElse(null);

        if (ordine.getStato().equals(OrdineType.VENDUTO) && generaDocumenti) {
            modello04 = creaModello04(ordine);
            scheda = creaSchedaVaccinazione(ordine);
        }

        return ordineMapper.toOrdineResponse(ordine, ordine.getDettagli(), modello04, scheda);
    }

    @Transactional
    public void patchStatoOrdine(Long id, OrdineType ordineType) {
        Ordine ordine = ordineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato"));

        ordine.setStato(ordineType);
        ordineRepository.save(ordine);

        if (ordine.getStato().equals(OrdineType.VENDUTO)) {
            creaModello04(ordine);
            creaSchedaVaccinazione(ordine);
        }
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

    private void manageLotti(List<DettaglioOrdineRequest> requests, Ordine ordine, List<Lotto> lottiToUpdate, DoubleAdder totaleOrdine) {
        for (DettaglioOrdineRequest detDto : requests) {

            // get lotto
            Lotto lotto = getLotto(detDto);

            // validazione quantità
            if (detDto.getQuantita() > lotto.getQuantitaCorrente()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dati ordine non validi: lotto con id " + detDto.getIdLotto() + " in locale " + lotto.getLocale().getNome() + " ha quantità corrente insufficiente");
            }

            // aggiorno quantità lotto e aggiungo alla lista lottiToUpdate
            lotto.setQuantitaCorrente(lotto.getQuantitaCorrente() - detDto.getQuantita());
            lottiToUpdate.add(lotto);

            // creo dettaglio ordine
            DettaglioOrdine det = ordineMapper.toDettaglioEntity(detDto);
            det.setId(null);
            det.setLotto(lotto);
            ordine.addDettaglio(det);
            // calcolo totale ordine
            totaleOrdine.add(detDto.getVenditaType().equals(VenditaType.AL_KG) ? detDto.getPeso() * detDto.getPrezzoUnitario() : detDto.getQuantita() * detDto.getPrezzoUnitario());
        }
    }

    private Lotto getLotto(DettaglioOrdineRequest detDto) {
        // validazione lotto: deve esistere e avere quantità sufficiente
        return this.lottoService
                .getById(detDto.getIdLotto())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dati ordine non validi: lotto con id " + detDto.getIdLotto() + " non esiste"));
    }

    private Cliente getCliente(Long request) {
        return
                this.clientService.findById(request)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dati ordine non validi: cliente con id " + request + " non esiste"));
    }

    private Modello04 creaModello04(Ordine ordine) {
        DocumentoGenerationResult res = documentoService.generaDocumento(DocumentoType.MODELLO04, ordine);
        Modello04 m = new Modello04();
        m.setOrdine(ordine);
        m.setNomeFile(res.getNomeFile());
        m.setBlobUrl(res.getBlobUrl());
        return modello04Repository.save(m);
    }

    private SchedaVaccinazione creaSchedaVaccinazione(Ordine ordine) {
        DocumentoGenerationResult res = documentoService.generaDocumento(DocumentoType.SCHEDA_VACCINAZIONE, ordine);
        SchedaVaccinazione s = new SchedaVaccinazione();
        s.setOrdine(ordine);
        s.setNomeFile(res.getNomeFile());
        s.setBlobUrl(res.getBlobUrl());
        return schedaVaccinazioneRepository.save(s);
    }
}

