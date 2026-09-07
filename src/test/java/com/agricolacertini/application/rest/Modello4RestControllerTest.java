package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4RigaRequest;
import com.agricolacertini.application.model.api.modello4.Modello4RigaResponse;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.business.service.Modello4Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class Modello4RestControllerTest {

    @Mock
    private Modello4Service modello4Service;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setUp() {
        Modello4RestController controller = new Modello4RestController(modello4Service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void getModello4_existingModello4_returnsMappedResponse() throws Exception {
        Modello4Response response = new Modello4Response();
        response.setDataDocumento(LocalDate.of(2026, 5, 1));
        response.setClienteNome("Mario");
        response.setClienteCognome("Rossi");
        response.setClienteIndirizzo("Via Roma 1");
        response.setClienteComune("Firenze");
        response.setClienteProvincia("FI");
        Modello4RigaResponse riga = new Modello4RigaResponse();
        riga.setId(9L);
        riga.setSpecie("Chianina");
        riga.setContenitori("2 gabbie");
        riga.setQuantita(4);
        riga.setCodiciDiProvenienza("IT001");
        response.setRighe(List.of(riga));

        when(modello4Service.getModello4(1L)).thenReturn(response);

        mockMvc.perform(get("/modello4").param("ordineId", "1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataDocumento").value("2026-05-01"))
                .andExpect(jsonPath("$.clienteNome").value("Mario"))
                .andExpect(jsonPath("$.clienteCognome").value("Rossi"))
                .andExpect(jsonPath("$.clienteIndirizzo").value("Via Roma 1"))
                .andExpect(jsonPath("$.clienteComune").value("Firenze"))
                .andExpect(jsonPath("$.clienteProvincia").value("FI"))
                .andExpect(jsonPath("$.righe", Matchers.hasSize(1)))
                .andExpect(jsonPath("$.righe[0].id").value(9))
                .andExpect(jsonPath("$.righe[0].specie").value("Chianina"))
                .andExpect(jsonPath("$.righe[0].contenitori").value("2 gabbie"))
                .andExpect(jsonPath("$.righe[0].quantita").value(4))
                .andExpect(jsonPath("$.righe[0].codiciDiProvenienza").value("IT001"));
    }

    @Test
    void getModello4_missingModello4_propagatesNotFound() throws Exception {
        when(modello4Service.getModello4(42L))
                .thenThrow(new Modello4NotFoundException("Modello04 non trovato per l'ordine con id 42"));

        mockMvc.perform(get("/modello4").param("ordineId", "42"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateModello4_validRequest_delegatesToServiceAndReturnsNoContent() throws Exception {
        Modello4RigaRequest riga = new Modello4RigaRequest();
        riga.setId(9L);
        riga.setSpecie("Chianina");
        riga.setQuantita(4);
        riga.setCodiciDiProvenienza("IT001");

        Modello4UpdateRequest request = new Modello4UpdateRequest();
        request.setDataDocumento(LocalDate.of(2026, 5, 1));
        request.setClienteNome("Mario");
        request.setClienteCognome("Rossi");
        request.setClienteIndirizzo("Via Roma 1");
        request.setClienteComune("Firenze");
        request.setClienteProvincia("FI");
        request.setRighe(List.of(riga));

        mockMvc.perform(put("/modello4")
                        .param("ordineId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        ArgumentCaptor<Modello4UpdateRequest> captor = ArgumentCaptor.forClass(Modello4UpdateRequest.class);
        verify(modello4Service).aggiornaModello4DaRichiesta(eq(1L), captor.capture());
        assertThat(captor.getValue().getRighe()).hasSize(1);
        assertThat(captor.getValue().getRighe().get(0).getId()).isEqualTo(9L);
    }

    @Test
    void updateModello4_missingModello4_propagatesNotFound() throws Exception {
        Modello4RigaRequest riga = new Modello4RigaRequest();
        riga.setId(9L);
        riga.setSpecie("Chianina");
        riga.setQuantita(4);
        riga.setCodiciDiProvenienza("IT001");

        Modello4UpdateRequest request = new Modello4UpdateRequest();
        request.setDataDocumento(LocalDate.of(2026, 5, 1));
        request.setClienteNome("Mario");
        request.setClienteCognome("Rossi");
        request.setClienteIndirizzo("Via Roma 1");
        request.setClienteComune("Firenze");
        request.setClienteProvincia("FI");
        request.setRighe(List.of(riga));

        org.mockito.Mockito.doThrow(new Modello4NotFoundException("Modello04 non trovato per l'ordine con id 42"))
                .when(modello4Service).aggiornaModello4DaRichiesta(eq(42L), any(Modello4UpdateRequest.class));

        mockMvc.perform(put("/modello4")
                        .param("ordineId", "42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}