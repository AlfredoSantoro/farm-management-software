package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.ordini.OrdineCreateRequest;
import com.agricolacertini.application.model.api.ordini.OrdineCreateResponse;
import com.agricolacertini.application.model.api.ordini.OrdineResponse;
import com.agricolacertini.application.model.domain.OrdineType;
import com.agricolacertini.business.service.OrdineService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrdineRestControllerTest {

    @Mock
    private OrdineService ordineService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setUp() {
        OrdineRestController controller = new OrdineRestController(ordineService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    private String validOrdineJsonWithSconto(String sconto) {
        return "{"
                + "\"data\":\"2026-03-15\","
                + "\"idCliente\":1,"
                + "\"stato\":\"CONFERMATO\","
                + "\"orderType\":\"macellato\","
                + "\"spesaMangime\":0,"
                + (sconto != null ? "\"sconto\":" + sconto + "," : "")
                + "\"dettagli\":[{\"idLotto\":10,\"quantita\":2,\"prezzoUnitario\":5.0,\"venditaType\":\"PER_UNITA\"}]"
                + "}";
    }

    @Test
    void createOrdine_withNegativeSconto_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/ordini")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validOrdineJsonWithSconto("-5.00")))
                .andExpect(status().isBadRequest());

        verify(ordineService, never()).createOrdine(any());
    }

    @Test
    void createOrdine_withValidSconto_forwardsScontoToService() throws Exception {
        OrdineCreateResponse response = new OrdineCreateResponse();
        response.setId(100L);
        response.setOrderType(OrdineType.MACELLATO);
        when(ordineService.createOrdine(any())).thenReturn(response);

        mockMvc.perform(post("/ordini")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validOrdineJsonWithSconto("3.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100));

        ArgumentCaptor<OrdineCreateRequest> captor = ArgumentCaptor.forClass(OrdineCreateRequest.class);
        verify(ordineService).createOrdine(captor.capture());
        assertThat(captor.getValue().getSconto()).isEqualTo(new BigDecimal("3.00"));
    }

    @Test
    void createOrdine_withoutSconto_forwardsNullSconto() throws Exception {
        OrdineCreateResponse response = new OrdineCreateResponse();
        response.setId(101L);
        response.setOrderType(OrdineType.MACELLATO);
        when(ordineService.createOrdine(any())).thenReturn(response);

        mockMvc.perform(post("/ordini")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validOrdineJsonWithSconto(null)))
                .andExpect(status().isOk());

        ArgumentCaptor<OrdineCreateRequest> captor = ArgumentCaptor.forClass(OrdineCreateRequest.class);
        verify(ordineService).createOrdine(captor.capture());
        assertThat(captor.getValue().getSconto()).isNull();
    }

    @Test
    void getOrdine_returnsScontoInResponseBody() throws Exception {
        OrdineResponse response = new OrdineResponse();
        response.setId(5L);
        response.setSconto(new BigDecimal("4.50"));
        response.setTotaleOrdine(new BigDecimal("15.50"));
        when(ordineService.getOrdine(5L)).thenReturn(response);

        mockMvc.perform(get("/ordini/{id}", 5L).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sconto").value(4.50))
                .andExpect(jsonPath("$.totaleOrdine").value(15.50));
    }
}