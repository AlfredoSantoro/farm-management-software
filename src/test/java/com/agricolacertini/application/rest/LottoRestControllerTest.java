package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.lotti.LottiLocaleDTO;
import com.agricolacertini.business.service.LottoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LottoRestControllerTest {

    @Mock
    private LottoService lottoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LottoRestController controller = new LottoRestController(lottoService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void findLottyByLocale_returnsQuantitaField() throws Exception {
        Long localeId = 3L;
        LottiLocaleDTO dto = new LottiLocaleDTO(
                10L, 1L, "Chianina", "Bianco", 2L, "IT001",
                LocalDate.of(2024, 1, 1), new BigDecimal("100.50"), 37);

        when(lottoService.findLottiByLocale(localeId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/lotti/locale/{localeId}", localeId).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idLotto").value(10))
                .andExpect(jsonPath("$[0].idAnimale").value(1))
                .andExpect(jsonPath("$[0].razza").value("Chianina"))
                .andExpect(jsonPath("$[0].colore").value("Bianco"))
                .andExpect(jsonPath("$[0].fornitoreId").value(2))
                .andExpect(jsonPath("$[0].codiceProvenienza").value("IT001"))
                .andExpect(jsonPath("$[0].prezzoUnitario").value(100.50))
                .andExpect(jsonPath("$[0].quantita").value(37));
    }
}