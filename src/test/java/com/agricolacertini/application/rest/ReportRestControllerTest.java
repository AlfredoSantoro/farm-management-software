package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.report.RazzaMorteDettaglio;
import com.agricolacertini.application.model.api.report.RazzaVenditaDettaglio;
import com.agricolacertini.application.model.api.report.ReportResponse;
import com.agricolacertini.business.service.ReportService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReportRestControllerTest {

    @Mock
    private ReportService reportService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setUp() {
        ReportRestController controller = new ReportRestController(reportService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void generaReport_giornaliero_returnsReportBody() throws Exception {
        ReportResponse response = new ReportResponse();
        response.setTotaleVenditeOrdine(new BigDecimal("800.00"));
        response.setTotaleVenditeMangime(new BigDecimal("50.00"));
        response.setTotaleVenditeScatole(new BigDecimal("20.00"));
        response.setNumeroDiOrdiniEffettuati(3L);
        response.setTotaleAnimaliVenduti(150);
        response.setTotaleMorti(10);
        response.setDettaglioRazzeVendute(new java.util.LinkedHashMap<>(java.util.Map.of(
                "Pollo", new RazzaVenditaDettaglio(100, new BigDecimal("500.00")))));
        response.setDettaglioRazzeMorte(new java.util.LinkedHashMap<>(java.util.Map.of(
                "Pollo", new RazzaMorteDettaglio(10, "Locale A"))));

        when(reportService.generaReport(any())).thenReturn(response);

        mockMvc.perform(post("/report")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"GIORNALIERO\",\"data\":\"2026-03-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroDiOrdiniEffettuati").value(3))
                .andExpect(jsonPath("$.totaleVenditeOrdine").value(800.00))
                .andExpect(jsonPath("$.totaleAnimaliVenduti").value(150))
                .andExpect(jsonPath("$.totaleMorti").value(10))
                .andExpect(jsonPath("$.dettaglioRazzeVendute.Pollo.quantita").value(100))
                .andExpect(jsonPath("$.dettaglioRazzeMorte.Pollo.locale").value("Locale A"));

        ArgumentCaptor<com.agricolacertini.application.model.api.report.ReportRequest> captor =
                ArgumentCaptor.forClass(com.agricolacertini.application.model.api.report.ReportRequest.class);
        verify(reportService).generaReport(captor.capture());
        assertThat(captor.getValue().getTipo()).isEqualTo(com.agricolacertini.application.model.domain.ReportType.GIORNALIERO);
        assertThat(captor.getValue().getData()).isEqualTo(java.time.LocalDate.of(2026, 3, 15));
    }

    @Test
    void generaReport_mensile_forwardsMeseAnno() throws Exception {
        when(reportService.generaReport(any())).thenReturn(new ReportResponse());

        mockMvc.perform(post("/report")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"MENSILE\",\"mese\":3,\"anno\":2026}"))
                .andExpect(status().isOk());

        ArgumentCaptor<com.agricolacertini.application.model.api.report.ReportRequest> captor =
                ArgumentCaptor.forClass(com.agricolacertini.application.model.api.report.ReportRequest.class);
        verify(reportService).generaReport(captor.capture());
        assertThat(captor.getValue().getMese()).isEqualTo(3);
        assertThat(captor.getValue().getAnno()).isEqualTo(2026);
    }
}