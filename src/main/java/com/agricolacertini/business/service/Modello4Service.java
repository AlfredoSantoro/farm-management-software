package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.modello4.Modello4DettaglioRequest;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.business.exception.Modello4NotFoundException;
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

    @Autowired
    public Modello4Service(Modello04Repository modello04Repository) {
        this.modello04Repository = modello04Repository;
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
    public void aggiornaModello4DaRichiesta(Modello4UpdateRequest request) {
        // aggiorna il modello04 e le sue righe esistenti con i dati ricevuti dall'API dedicata: non crea
        // un nuovo modello04, non duplica righe e non tocca in alcun modo i DettaglioOrdine dell'ordine
        Modello04 modello4 = modello04Repository.findByOrdineId(request.getIdOrdine())
                .orElseThrow(() -> new Modello4NotFoundException("Modello04 non trovato per l'ordine con id " + request.getIdOrdine()));

        modello4.setDataDocumento(request.getData());
        modello4.setClienteNome(request.getNomeCliente());
        modello4.setClienteCognome(request.getCognomeCliente());
        modello4.setClienteIndirizzo(request.getIndirizzoCliente());
        modello4.setClienteComune(request.getComuneCliente());
        modello4.setClienteProvincia(request.getProvinciaCliente());

        for (Modello4DettaglioRequest dettaglioRequest : request.getDettagli()) {
            Modello4Riga riga = modello4.getRighe().stream()
                    .filter(r -> dettaglioRequest.getId().equals(r.getIdDettaglioOrdine()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Dati modello04 non validi: dettaglio con id " + dettaglioRequest.getId() + " non esiste per l'ordine " + request.getIdOrdine()));
            riga.setSpecie(dettaglioRequest.getSpecie());
            riga.setQuantita(dettaglioRequest.getQuantita());
            riga.setContenitori(dettaglioRequest.getContenitori());
            riga.setCodiciDiProvenienza(dettaglioRequest.getCodiceProvenienza());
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
