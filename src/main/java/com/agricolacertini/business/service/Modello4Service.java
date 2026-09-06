package com.agricolacertini.business.service;

import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Modello4Riga;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.repository.Modello04Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private Modello04 popolaEDaiValoriOrdine(Modello04 modello4, Ordine ordine) {
        modello4.setDataDocumento(ordine.getData());
        modello4.setClienteNome(ordine.getCliente().getNome());
        modello4.setClienteCognome(ordine.getCliente().getCognome());
        modello4.setClienteIndirizzo(ordine.getCliente().getIndirizzo());
        modello4.setClienteComune(ordine.getCliente().getComune());
        modello4.setClienteProvincia(ordine.getCliente().getProvincia());

        ordine.getDettagli().forEach(dettaglioOrdine -> {
            Modello4Riga riga = new Modello4Riga();
            riga.setSpecie(dettaglioOrdine.getLotto().getAnimale().getRazza());
            riga.setQuantita(dettaglioOrdine.getQuantita());
            riga.setCodiciDiProvenienza(dettaglioOrdine.getLotto().getFornitore().getCodiceProvenienza());
            modello4.addRiga(riga);
        });

        return modello04Repository.save(modello4);
    }
}
