package com.agricolacertini.business.service;

import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.Modello04Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Modello4ServiceTest {

    @Mock
    private Modello04Repository modello04Repository;

    @InjectMocks
    private Modello4Service modello4Service;

    @Test
    void creaModello4_populatesHeaderAndRigheFromOrdine() {
        Cliente cliente = new Cliente();
        cliente.setNome("Mario");
        cliente.setCognome("Rossi");
        cliente.setIndirizzo("Via Roma 1");
        cliente.setComune("Firenze");
        cliente.setProvincia("FI");

        Fornitore fornitore = new Fornitore();
        fornitore.setCodiceProvenienza("IT001");

        Animale animale = new Animale("Chianina", "Bianco", null);

        Lotto lotto = new Lotto();
        lotto.setAnimale(animale);
        lotto.setFornitore(fornitore);

        DettaglioOrdine dettaglio = new DettaglioOrdine();
        dettaglio.setLotto(lotto);
        dettaglio.setQuantita(4);

        Ordine ordine = new Ordine();
        ordine.setId(1L);
        ordine.setData(LocalDate.of(2026, 1, 15));
        ordine.setCliente(cliente);
        ordine.setDettagli(List.of(dettaglio));

        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        modello4Service.creaModello4(ordine);

        ArgumentCaptor<Modello04> captor = ArgumentCaptor.forClass(Modello04.class);
        verify(modello04Repository).save(captor.capture());
        Modello04 salvato = captor.getValue();

        assertThat(salvato.getOrdine()).isEqualTo(ordine);
        assertThat(salvato.getDataDocumento()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(salvato.getClienteNome()).isEqualTo("Mario");
        assertThat(salvato.getClienteCognome()).isEqualTo("Rossi");
        assertThat(salvato.getClienteIndirizzo()).isEqualTo("Via Roma 1");
        assertThat(salvato.getClienteComune()).isEqualTo("Firenze");
        assertThat(salvato.getClienteProvincia()).isEqualTo("FI");
        // nomeFile e blobName non sono valorizzati alla creazione: se ne occupa la generazione del documento
        assertThat(salvato.getNomeFile()).isNull();
        assertThat(salvato.getBlobName()).isNull();

        assertThat(salvato.getRighe()).hasSize(1);
        assertThat(salvato.getRighe().get(0).getSpecie()).isEqualTo("Chianina");
        assertThat(salvato.getRighe().get(0).getQuantita()).isEqualTo(4);
        assertThat(salvato.getRighe().get(0).getCodiciDiProvenienza()).isEqualTo("IT001");
        assertThat(salvato.getRighe().get(0).getModello4()).isEqualTo(salvato);
    }

    private Ordine buildOrdineAggiornato(Cliente cliente) {
        Fornitore fornitore = new Fornitore();
        fornitore.setCodiceProvenienza("IT999");

        Animale animale = new Animale("Maremmana", "Grigio", null);

        Lotto lotto = new Lotto();
        lotto.setAnimale(animale);
        lotto.setFornitore(fornitore);

        DettaglioOrdine dettaglio = new DettaglioOrdine();
        dettaglio.setLotto(lotto);
        dettaglio.setQuantita(9);

        Ordine ordine = new Ordine();
        ordine.setId(1L);
        ordine.setData(LocalDate.of(2026, 3, 1));
        ordine.setCliente(cliente);
        ordine.setDettagli(List.of(dettaglio));
        return ordine;
    }

    @Test
    void aggiornaModello4_existingRecord_updatesHeaderAndReplacesRigheWithoutDuplicating() {
        Modello04 esistente = new Modello04();
        esistente.setProgressivo(5L);
        esistente.setNomeFile("vecchio.pdf");
        esistente.setBlobName("vendite/2025/vecchio.pdf");
        esistente.setDataDocumento(LocalDate.of(2025, 1, 1));
        esistente.setClienteNome("VecchioNome");

        Modello4Riga vecchiaRiga = new Modello4Riga();
        vecchiaRiga.setSpecie("Chianina");
        vecchiaRiga.setQuantita(1);
        esistente.addRiga(vecchiaRiga);

        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente cliente = new Cliente();
        cliente.setNome("NuovoNome");
        cliente.setCognome("NuovoCognome");
        cliente.setIndirizzo("Nuovo Indirizzo");
        cliente.setComune("Siena");
        cliente.setProvincia("SI");
        Ordine ordine = buildOrdineAggiornato(cliente);

        modello4Service.aggiornaModello4(ordine);

        ArgumentCaptor<Modello04> captor = ArgumentCaptor.forClass(Modello04.class);
        verify(modello04Repository).save(captor.capture());
        Modello04 salvato = captor.getValue();

        // il record esistente viene riutilizzato (progressivo/nomeFile/blobName invariati), non ricreato
        assertThat(salvato).isSameAs(esistente);
        assertThat(salvato.getProgressivo()).isEqualTo(5L);
        assertThat(salvato.getNomeFile()).isEqualTo("vecchio.pdf");
        assertThat(salvato.getBlobName()).isEqualTo("vendite/2025/vecchio.pdf");

        // header aggiornato con i dati ordine correnti
        assertThat(salvato.getDataDocumento()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(salvato.getClienteNome()).isEqualTo("NuovoNome");
        assertThat(salvato.getClienteComune()).isEqualTo("Siena");

        // le righe vengono sostituite, non accumulate
        assertThat(salvato.getRighe()).hasSize(1);
        assertThat(salvato.getRighe().get(0).getSpecie()).isEqualTo("Maremmana");
        assertThat(salvato.getRighe().get(0).getQuantita()).isEqualTo(9);
    }

    @Test
    void aggiornaModello4_missingRecord_createsNewOneInstead() {
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.empty());
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente cliente = new Cliente();
        cliente.setNome("NuovoNome");
        cliente.setCognome("NuovoCognome");
        Ordine ordine = buildOrdineAggiornato(cliente);

        modello4Service.aggiornaModello4(ordine);

        ArgumentCaptor<Modello04> captor = ArgumentCaptor.forClass(Modello04.class);
        verify(modello04Repository).save(captor.capture());
        Modello04 salvato = captor.getValue();

        assertThat(salvato.getOrdine()).isEqualTo(ordine);
        assertThat(salvato.getClienteNome()).isEqualTo("NuovoNome");
        assertThat(salvato.getRighe()).hasSize(1);
    }
}
