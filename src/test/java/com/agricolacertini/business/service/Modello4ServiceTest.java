package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4RigaRequest;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.business.mapper.Modello4Mapper;
import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.Modello04Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Modello4ServiceTest {

    @Mock
    private Modello04Repository modello04Repository;

    @Mock
    private Modello4Mapper modello4Mapper;

    @InjectMocks
    private Modello4Service modello4Service;

    @BeforeEach
    void setUpMapperAnswers() {
        // il mapper reale copia i campi editabili dal dto all'entita': qui simuliamo lo stesso
        // comportamento cosi' da poter verificare l'orchestrazione fatta dal service sui dati risultanti
        lenient().doAnswer(invocation -> {
            Modello4UpdateRequest dto = invocation.getArgument(0);
            Modello04 entity = invocation.getArgument(1);
            entity.setDataDocumento(dto.getDataDocumento());
            entity.setClienteNome(dto.getClienteNome());
            entity.setClienteCognome(dto.getClienteCognome());
            entity.setClienteIndirizzo(dto.getClienteIndirizzo());
            entity.setClienteComune(dto.getClienteComune());
            entity.setClienteProvincia(dto.getClienteProvincia());
            return null;
        }).when(modello4Mapper).updateModello4FromRequest(any(), any());

        lenient().doAnswer(invocation -> {
            Modello4RigaRequest dto = invocation.getArgument(0);
            Modello4Riga entity = invocation.getArgument(1);
            entity.setSpecie(dto.getSpecie());
            entity.setContenitori(dto.getContenitori());
            entity.setQuantita(dto.getQuantita());
            entity.setCodiciDiProvenienza(dto.getCodiciDiProvenienza());
            return null;
        }).when(modello4Mapper).updateRigaFromRequest(any(), any());
    }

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
        dettaglio.setId(77L);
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
        // la riga mantiene il riferimento al dettaglio ordine da cui e' stata generata
        assertThat(salvato.getRighe().get(0).getIdDettaglioOrdine()).isEqualTo(77L);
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

    private Modello04 buildModello04ConDueRighe() {
        Modello04 modello4 = new Modello04();
        modello4.setProgressivo(5L);
        modello4.setNomeFile("modello4.pdf");
        modello4.setDataDocumento(LocalDate.of(2025, 1, 1));
        modello4.setClienteNome("VecchioNome");

        Modello4Riga riga1 = new Modello4Riga();
        riga1.setId(1L);
        riga1.setIdDettaglioOrdine(101L);
        riga1.setSpecie("Chianina");
        riga1.setQuantita(1);
        riga1.setCodiciDiProvenienza("IT001");
        modello4.addRiga(riga1);

        Modello4Riga riga2 = new Modello4Riga();
        riga2.setId(2L);
        riga2.setIdDettaglioOrdine(102L);
        riga2.setSpecie("Maremmana");
        riga2.setQuantita(2);
        riga2.setCodiciDiProvenienza("IT002");
        modello4.addRiga(riga2);

        return modello4;
    }

    private Modello4UpdateRequest buildUpdateRequest(List<Modello4RigaRequest> righe) {
        Modello4UpdateRequest request = new Modello4UpdateRequest();
        request.setDataDocumento(LocalDate.of(2026, 5, 1));
        request.setClienteNome("NuovoNome");
        request.setClienteCognome("NuovoCognome");
        request.setClienteIndirizzo("Nuovo Indirizzo");
        request.setClienteComune("Siena");
        request.setClienteProvincia("SI");
        request.setRighe(righe);
        return request;
    }

    @Test
    void aggiornaModello4DaRichiesta_updatesHeaderAndMatchingRigheInPlaceById() {
        Modello04 esistente = buildModello04ConDueRighe();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Modello4RigaRequest rigaRequest = new Modello4RigaRequest();
        rigaRequest.setId(1L); // id proprio della Modello4Riga, non l'idDettaglioOrdine (101L)
        rigaRequest.setSpecie("Chianina modificata");
        rigaRequest.setQuantita(7);
        rigaRequest.setContenitori("2 gabbie");
        rigaRequest.setCodiciDiProvenienza("IT777");

        Modello4UpdateRequest request = buildUpdateRequest(List.of(rigaRequest));

        modello4Service.aggiornaModello4DaRichiesta(1L, request);

        ArgumentCaptor<Modello04> captor = ArgumentCaptor.forClass(Modello04.class);
        verify(modello04Repository).save(captor.capture());
        Modello04 salvato = captor.getValue();

        // stesso record, non ricreato
        assertThat(salvato).isSameAs(esistente);
        assertThat(salvato.getProgressivo()).isEqualTo(5L);
        assertThat(salvato.getNomeFile()).isEqualTo("modello4.pdf");

        // header aggiornato
        assertThat(salvato.getDataDocumento()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(salvato.getClienteNome()).isEqualTo("NuovoNome");
        assertThat(salvato.getClienteComune()).isEqualTo("Siena");

        // nessuna riga creata/duplicata: ne esistevano 2, restano 2
        assertThat(salvato.getRighe()).hasSize(2);

        // solo la riga corrispondente all'id richiesto viene aggiornata, e il suo id non cambia
        Modello4Riga rigaAggiornata = salvato.getRighe().stream()
                .filter(r -> r.getId().equals(1L)).findFirst().orElseThrow();
        assertThat(rigaAggiornata.getSpecie()).isEqualTo("Chianina modificata");
        assertThat(rigaAggiornata.getQuantita()).isEqualTo(7);
        assertThat(rigaAggiornata.getContenitori()).isEqualTo("2 gabbie");
        assertThat(rigaAggiornata.getCodiciDiProvenienza()).isEqualTo("IT777");
        assertThat(rigaAggiornata.getIdDettaglioOrdine()).isEqualTo(101L);

        // la riga non toccata dalla richiesta resta invariata
        Modello4Riga rigaInvariata = salvato.getRighe().stream()
                .filter(r -> r.getId().equals(2L)).findFirst().orElseThrow();
        assertThat(rigaInvariata.getSpecie()).isEqualTo("Maremmana");
        assertThat(rigaInvariata.getQuantita()).isEqualTo(2);
    }

    @Test
    void aggiornaModello4DaRichiesta_missingModello4_throwsModello4NotFoundException() {
        when(modello04Repository.findByOrdineId(99L)).thenReturn(Optional.empty());

        Modello4RigaRequest rigaRequest = new Modello4RigaRequest();
        rigaRequest.setId(1L);
        rigaRequest.setSpecie("Chianina");
        rigaRequest.setQuantita(1);
        rigaRequest.setCodiciDiProvenienza("IT001");
        Modello4UpdateRequest request = buildUpdateRequest(List.of(rigaRequest));

        assertThatThrownBy(() -> modello4Service.aggiornaModello4DaRichiesta(99L, request))
                .isInstanceOf(Modello4NotFoundException.class);
        verify(modello04Repository, never()).save(any());
    }

    @Test
    void aggiornaModello4DaRichiesta_unknownRigaId_throwsBadRequest() {
        Modello04 esistente = buildModello04ConDueRighe();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));

        Modello4RigaRequest rigaSconosciuta = new Modello4RigaRequest();
        rigaSconosciuta.setId(999L);
        rigaSconosciuta.setSpecie("Chianina");
        rigaSconosciuta.setQuantita(1);
        rigaSconosciuta.setCodiciDiProvenienza("IT001");
        Modello4UpdateRequest request = buildUpdateRequest(List.of(rigaSconosciuta));

        assertThatThrownBy(() -> modello4Service.aggiornaModello4DaRichiesta(1L, request))
                .isInstanceOf(ResponseStatusException.class);
        verify(modello04Repository, never()).save(any());
    }

    @Test
    void aggiornaModello4DaRichiesta_neverModifiesRigaId() {
        Modello04 esistente = buildModello04ConDueRighe();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Modello4RigaRequest rigaRequest = new Modello4RigaRequest();
        rigaRequest.setId(1L);
        rigaRequest.setSpecie("Chianina modificata");
        rigaRequest.setQuantita(7);
        rigaRequest.setCodiciDiProvenienza("IT777");
        Modello4UpdateRequest request = buildUpdateRequest(List.of(rigaRequest));

        modello4Service.aggiornaModello4DaRichiesta(1L, request);

        // gli id delle righe (e il riferimento al DettaglioOrdine) restano invariati
        assertThat(esistente.getRighe().get(0).getId()).isEqualTo(1L);
        assertThat(esistente.getRighe().get(0).getIdDettaglioOrdine()).isEqualTo(101L);
        assertThat(esistente.getRighe().get(1).getId()).isEqualTo(2L);
        assertThat(esistente.getRighe().get(1).getIdDettaglioOrdine()).isEqualTo(102L);
    }

    @Test
    void getModello4_existingRecord_returnsMappedResponse() {
        Modello04 esistente = buildModello04ConDueRighe();
        Modello4Response response = new Modello4Response();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello4Mapper.toResponse(esistente)).thenReturn(response);

        Modello4Response result = modello4Service.getModello4(1L);

        assertThat(result).isSameAs(response);
        verify(modello04Repository, never()).save(any());
    }

    @Test
    void getModello4_missingRecord_throwsModello4NotFoundException() {
        when(modello04Repository.findByOrdineId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> modello4Service.getModello4(99L))
                .isInstanceOf(Modello4NotFoundException.class);
        verify(modello4Mapper, never()).toResponse(any());
    }
}
