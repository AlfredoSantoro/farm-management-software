package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4RigaRequest;
import com.agricolacertini.application.model.api.modello4.Modello4RigaResponse;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Modello4Riga;
import com.agricolacertini.persistence.entity.Ordine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class Modello4MapperTest {

    private Modello4Mapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new Modello4MapperImpl();
    }

    @Test
    void toResponse_mapsHeaderAndRighe() {
        Modello04 modello4 = new Modello04();
        modello4.setDataDocumento(LocalDate.of(2026, 5, 1));
        modello4.setClienteNome("Mario");
        modello4.setClienteCognome("Rossi");
        modello4.setClienteIndirizzo("Via Roma 1");
        modello4.setClienteComune("Firenze");
        modello4.setClienteProvincia("FI");

        Modello4Riga riga = new Modello4Riga();
        riga.setId(9L);
        riga.setSpecie("Chianina");
        riga.setContenitori("2 gabbie");
        riga.setQuantita(4);
        riga.setCodiciDiProvenienza("IT001");
        modello4.addRiga(riga);

        Modello4Response response = mapper.toResponse(modello4);

        assertThat(response.getDataDocumento()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(response.getClienteNome()).isEqualTo("Mario");
        assertThat(response.getClienteCognome()).isEqualTo("Rossi");
        assertThat(response.getClienteIndirizzo()).isEqualTo("Via Roma 1");
        assertThat(response.getClienteComune()).isEqualTo("Firenze");
        assertThat(response.getClienteProvincia()).isEqualTo("FI");

        assertThat(response.getRighe()).hasSize(1);
        Modello4RigaResponse rigaResponse = response.getRighe().get(0);
        assertThat(rigaResponse.getId()).isEqualTo(9L);
        assertThat(rigaResponse.getSpecie()).isEqualTo("Chianina");
        assertThat(rigaResponse.getContenitori()).isEqualTo("2 gabbie");
        assertThat(rigaResponse.getQuantita()).isEqualTo(4);
        assertThat(rigaResponse.getCodiciDiProvenienza()).isEqualTo("IT001");
    }

    @Test
    void updateModello4FromRequest_updatesOnlyEditableHeaderFields() {
        Ordine ordine = new Ordine();
        ordine.setId(1L);

        Modello04 modello4 = new Modello04();
        modello4.setProgressivo(5L);
        modello4.setNomeFile("modello4.pdf");
        modello4.setSerie("5");
        modello4.setBlobName("vendite/2025/modello4.pdf");
        modello4.setOrdine(ordine);
        modello4.setClienteNome("VecchioNome");

        Modello4UpdateRequest request = new Modello4UpdateRequest();
        request.setDataDocumento(LocalDate.of(2026, 5, 1));
        request.setClienteNome("NuovoNome");
        request.setClienteCognome("NuovoCognome");
        request.setClienteIndirizzo("Nuovo Indirizzo");
        request.setClienteComune("Siena");
        request.setClienteProvincia("SI");
        request.setRighe(java.util.List.of());

        mapper.updateModello4FromRequest(request, modello4);

        assertThat(modello4.getDataDocumento()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(modello4.getClienteNome()).isEqualTo("NuovoNome");
        assertThat(modello4.getClienteCognome()).isEqualTo("NuovoCognome");
        assertThat(modello4.getClienteIndirizzo()).isEqualTo("Nuovo Indirizzo");
        assertThat(modello4.getClienteComune()).isEqualTo("Siena");
        assertThat(modello4.getClienteProvincia()).isEqualTo("SI");

        // campi non editabili dalla richiesta: restano invariati
        assertThat(modello4.getProgressivo()).isEqualTo(5L);
        assertThat(modello4.getNomeFile()).isEqualTo("modello4.pdf");
        assertThat(modello4.getSerie()).isEqualTo("5");
        assertThat(modello4.getBlobName()).isEqualTo("vendite/2025/modello4.pdf");
        assertThat(modello4.getOrdine()).isEqualTo(ordine);
    }

    @Test
    void updateRigaFromRequest_updatesEditableFieldsButNeverId() {
        Modello04 modello4 = new Modello04();
        Modello4Riga riga = new Modello4Riga();
        riga.setId(1L);
        riga.setIdDettaglioOrdine(101L);
        riga.setSpecie("VecchiaSpecie");
        modello4.addRiga(riga);

        Modello4RigaRequest request = new Modello4RigaRequest();
        request.setId(999L); // valore diverso: deve essere ignorato dal mapper
        request.setSpecie("Chianina modificata");
        request.setContenitori("2 gabbie");
        request.setQuantita(7);
        request.setCodiciDiProvenienza("IT777");

        mapper.updateRigaFromRequest(request, riga);

        assertThat(riga.getSpecie()).isEqualTo("Chianina modificata");
        assertThat(riga.getContenitori()).isEqualTo("2 gabbie");
        assertThat(riga.getQuantita()).isEqualTo(7);
        assertThat(riga.getCodiciDiProvenienza()).isEqualTo("IT777");

        // id e riferimento al modello4/DettaglioOrdine non vengono mai toccati
        assertThat(riga.getId()).isEqualTo(1L);
        assertThat(riga.getIdDettaglioOrdine()).isEqualTo(101L);
        assertThat(riga.getModello4()).isEqualTo(modello4);
    }
}