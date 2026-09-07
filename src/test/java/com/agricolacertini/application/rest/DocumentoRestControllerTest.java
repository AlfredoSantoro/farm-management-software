package com.agricolacertini.application.rest;

import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.business.service.DocumentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DocumentoRestControllerTest {

    @Mock
    private DocumentoService documentoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DocumentoRestController controller = new DocumentoRestController(documentoService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getModello4Pdf_existingModello4_returnsPdfWithInlineDisposition() throws Exception {
        byte[] pdfContent = "%PDF-1.4 fake content".getBytes();
        when(documentoService.generaPdfModello4Esistente(1L)).thenReturn(pdfContent);

        mockMvc.perform(get("/documenti/modello4/{ordineId}", 1L))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "inline; filename=\"MODELLO4_1.pdf\""))
                .andExpect(content().bytes(pdfContent));
    }

    @Test
    void getModello4Pdf_missingModello4_propagatesNotFound() throws Exception {
        when(documentoService.generaPdfModello4Esistente(42L))
                .thenThrow(new Modello4NotFoundException("Modello04 non trovato per l'ordine con id 42"));

        mockMvc.perform(get("/documenti/modello4/{ordineId}", 42L))
                .andExpect(status().isNotFound());
    }
}
