package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4RigaRequest;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.business.mapper.Modello4Mapper;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Modello4Riga;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.repository.Modello04Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class Modello4Service {

    private final Modello04Repository modello04Repository;
    private final Modello4Mapper modello4Mapper;

    @Autowired
    public Modello4Service(Modello04Repository modello04Repository, Modello4Mapper modello4Mapper) {
        this.modello04Repository = modello04Repository;
        this.modello4Mapper = modello4Mapper;
    }

    @Transactional(readOnly = true)
    public Modello4Response getModello4(Long ordineId) {
        Modello04 modello4 = modello04Repository.findByOrdineId(ordineId)
                .orElseThrow(() -> new Modello4NotFoundException("Modello04 non trovato per l'ordine con id " + ordineId));
        return modello4Mapper.toResponse(modello4);
    }

    @Transactional
    public Modello04 creaModello4(Ordine ordine) {
        // il modello04 e le sue righe sono indipendenti dai dettagli ordine: vengono inizializzati con i
        // dati di vendita correnti, ma da questo momento in poi possono essere modificati separatamente
        Modello04 modello4 = new Modello04();
        modello4.setOrdine(ordine);
        return this.popolaEDaiValoriOrdine(modello4, ordine);
    }

    @Transactional
    public Modello04 aggiornaModello4(Ordine ordine) {
        // aggiorno il modello04 esistente (senza crearne uno nuovo se gia' presente) e ricreo le righe in
        // base ai dettagli ordine correnti, senza duplicare i DettaglioOrdine
        Modello04 modello4 = modello04Repository.findByOrdineId(ordine.getId())
                .orElseGet(() -> {
                    Modello04 nuovo = new Modello04();
                    nuovo.setOrdine(ordine);
                    return nuovo;
                });
        modello4.getRighe().clear();
        return this.popolaEDaiValoriOrdine(modello4, ordine);
    }

    @Transactional
    public void aggiornaModello4DaRichiesta(Long ordineId, Modello4UpdateRequest request) {
        // aggiorna il modello04 e le sue righe esistenti con i dati ricevuti dall'API dedicata: non crea
        // un nuovo modello04, non duplica righe e non tocca in alcun modo i DettaglioOrdine dell'ordine
        Modello04 modello4 = modello04Repository.findByOrdineId(ordineId)
                .orElseThrow(() -> new Modello4NotFoundException("Modello04 non trovato per l'ordine con id " + ordineId));

        modello4Mapper.updateModello4FromRequest(request, modello4);

        // le righe vengono identificate e aggiornate tramite il proprio id (mai modificato): nessun
        // riferimento al DettaglioOrdine e' coinvolto nel matching
        for (Modello4RigaRequest rigaRequest : request.getRighe()) {
            Modello4Riga riga = modello4.getRighe().stream()
                    .filter(r -> rigaRequest.getId().equals(r.getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Dati modello04 non validi: riga con id " + rigaRequest.getId() + " non esiste per l'ordine " + ordineId));
            modello4Mapper.updateRigaFromRequest(rigaRequest, riga);
        }

        modello04Repository.save(modello4);
    }

    private Modello04 popolaEDaiValoriOrdine(Modello04 modello4, Ordine ordine) {
        modello4.setDataDocumento(ordine.getData());
        modello4.setClienteNome(ordine.getCliente().getNome());
        modello4.setClienteCognome(ordine.getCliente().getCognome());
        modello4.setClienteIndirizzo(ordine.getCliente().getIndirizzo());
        modello4.setClienteComune(ordine.getCliente().getComune());
        modello4.setClienteProvincia(ordine.getCliente().getProvincia());

        ordine.getDettagli().forEach(dettaglioOrdine -> {
            Modello4Riga riga = new Modello4Riga();
            riga.setIdDettaglioOrdine(dettaglioOrdine.getId());
            riga.setSpecie(dettaglioOrdine.getLotto().getAnimale().getRazza());
            riga.setQuantita(dettaglioOrdine.getQuantita());
            riga.setCodiciDiProvenienza(dettaglioOrdine.getLotto().getFornitore().getCodiceProvenienza());
            riga.setContenitori(ordine.getNoteScatole() != null ? "Scatole di cartone " : "");
            modello4.addRiga(riga);
        });

        return modello04Repository.save(modello4);
    }
}
