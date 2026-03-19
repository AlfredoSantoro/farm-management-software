package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.ordini.*;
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

import java.util.List;
import java.util.concurrent.atomic.DoubleAdder;

@Service
public class OrdineService {

    private final OrdineRepository ordineRepository;
    private final DettaglioOrdineRepository dettaglioOrdineRepository;
    private final Modello04Repository modello04Repository;
    private final SchedaVaccinazioneRepository schedaVaccinazioneRepository;
    private final OrdineMapper ordineMapper;
    private final ClientService clientService;
    private final LottoService lottoService;

    @Autowired
    public OrdineService(OrdineRepository ordineRepository,
                         DettaglioOrdineRepository dettaglioOrdineRepository,
                         Modello04Repository modello04Repository,
                         SchedaVaccinazioneRepository schedaVaccinazioneRepository,
                         OrdineMapper ordineMapper,
                         ClientService clientService,
                         LottoService lottoService) {
        this.ordineRepository = ordineRepository;
        this.dettaglioOrdineRepository = dettaglioOrdineRepository;
        this.modello04Repository = modello04Repository;
        this.schedaVaccinazioneRepository = schedaVaccinazioneRepository;
        this.ordineMapper = ordineMapper;
        this.clientService = clientService;
        this.lottoService = lottoService;
    }

    @Transactional
    public void createOrdine(OrdineCreateRequest request) {
        // check cliente
        final Cliente cliente = getCliente(request.getIdCliente());
        // set totaleOrdine
        final DoubleAdder totaleOrdine = new DoubleAdder(); // calcolo totale da dettagli
        totaleOrdine.add(0.0);
        // mapping dati ordine (esclusi dettagli e cliente)
        Ordine ordine = ordineMapper.toEntity(request);
        ordine.setId(null);
        ordine.setCliente(cliente);
        // gestione lotti e dettagli ordine
        this.manageLottiAndDettagliOrdine(request.getDettagli(), ordine, totaleOrdine);
        // set totale ordine
        if (request.getSpesaMangime() != null)
            ordine.setTotale(request.getSpesaMangime().doubleValue() + totaleOrdine.doubleValue());
        if (request.getSpesaScatole() != null)
            ordine.setTotale(ordine.getTotale() + request.getSpesaScatole().doubleValue());
        // con questo save, aggiorno la quantità dei lotti, creo ordine e i suoi dettagli
        this.ordineRepository.save(ordine);
    }

    @Transactional
    public void updateOrdine(Long id, OrdineUpdateRequest request) {
        // check ordine esistente
        Ordine ordine = this.findById(id);
        // check cliente esistente
        Cliente cliente = getCliente(request.getIdCliente());
        ordine.setCliente(cliente);
        // set totaleOrdine
        final DoubleAdder totaleOrdine = new DoubleAdder(); // calcolo totale da dettagli
        totaleOrdine.add(0.0);
        // mapping dati aggiornati ordine (esclusi dettagli e cliente)
        ordineMapper.updateOrdineFromDto(request, ordine);
        ordine.removeDettagliAndUpdateLottoQnt();
        // gestione lotti e dettagli ordine
        manageLottiAndDettagliOrdine(request.getDettagli(), ordine, totaleOrdine);
        // set totale ordine
        if (request.getSpesaMangime() != null)
            ordine.setTotale(request.getSpesaMangime().doubleValue() + totaleOrdine.doubleValue());
        if (request.getSpesaScatole() != null)
            ordine.setTotale(ordine.getTotale() + request.getSpesaScatole().doubleValue());
        // con questo save, aggiorno la quantità dei lotti, creo ordine e i suoi dettagli
        this.ordineRepository.save(ordine);
    }

    @Transactional
    public void patchStatoOrdine(Long id, OrdineType ordineType) {
        Ordine ordine = this.findById(id);
        ordine.setStato(ordineType);
        ordineRepository.save(ordine);
    }

    @Transactional(readOnly = true)
    public OrdineResponse getOrdine(Long id) {
        Ordine ordine = this.findById(id);
        List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdineId(id);
        OrdineResponse ordineResponse = ordineMapper.toOrdineResponse(ordine);
        ordineResponse.setDettagli(dettagli
                .stream()
                .map(this.ordineMapper::toDettaglioResponse)
                .toList());
        return ordineResponse;
    }

    protected Ordine findById(Long id) {
        return ordineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato"));
    }

    @Transactional(readOnly = true)
    public Page<OrdineListItemResponse> listOrdini(Pageable pageable) {
        Page<Ordine> page = ordineRepository.findAll(pageable);

        return page.map(o -> {
            Modello04 m = modello04Repository.findByOrdineId(o.getId()).orElse(null);
            SchedaVaccinazione s = schedaVaccinazioneRepository.findByOrdineId(o.getId()).orElse(null);
            return ordineMapper.toOrdineListItem(o);
        });
    }

    private void manageLottiAndDettagliOrdine(List<DettaglioOrdineRequest> dettaglioOrdineRequests,
                                              Ordine ordine, DoubleAdder totaleOrdine) {
        for (DettaglioOrdineRequest detDto : dettaglioOrdineRequests) {
            // gestione Lotto
            Lotto lotto = getLotto(detDto);
            this.checkQuantitaLotto(detDto, lotto);
            this.updateQuantitaLotto(detDto, lotto);

            // gestione dettaglio ordine
            DettaglioOrdine det = ordineMapper.toDettaglioEntity(detDto);
            det.setId(null);
            det.setLotto(lotto);
            ordine.addDettaglio(det);
            // calcolo totale ordine
            totaleOrdine.add(detDto.getVenditaType().equals(VenditaType.AL_KG) ? detDto.getPeso() * detDto.getPrezzoUnitario() : detDto.getQuantita() * detDto.getPrezzoUnitario());
        }
    }

    private void updateQuantitaLotto(DettaglioOrdineRequest detDto, Lotto lotto) {
        lotto.setQuantitaCorrente(lotto.getQuantitaCorrente() - detDto.getQuantita());
    }

    private void checkQuantitaLotto(DettaglioOrdineRequest detDto, Lotto lotto) {
        // validazione quantità
        if (detDto.getQuantita() > lotto.getQuantitaCorrente()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dati ordine non validi: lotto con id " + detDto.getIdLotto() + " in locale " + lotto.getLocale().getNome() + " ha quantità corrente insufficiente");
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
}

