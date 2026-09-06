package com.agricolacertini.business.service;

import com.agricolacertini.application.model.domain.DocumentiVenditaResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceTest {

    @Mock
    private OrdineService ordineService;
    @Mock
    private Modello04Repository modello04Repository;
    @Mock
    private TemplateEngine templateEngine;
    @Mock
    private EntityManager entityManager;
    @Mock
    private SchedaVaccinazioneRepository schedaVaccinazioneRepository;

    @InjectMocks
    private DocumentoService documentoService;

    private static final String MINIMAL_HTML = "<html><body>test</body></html>";

    @BeforeEach
    void setUp() {
        Ordine ordine = buildOrdine();
        when(ordineService.findById(1L)).thenReturn(ordine);

        lenient().when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> {
            Modello04 m = invocation.getArgument(0);
            m.setProgressivo(1L);
            return m;
        });
        lenient().when(schedaVaccinazioneRepository.save(any(SchedaVaccinazione.class))).thenAnswer(invocation -> {
            SchedaVaccinazione s = invocation.getArgument(0);
            s.setId(1L);
            return s;
        });
        lenient().when(templateEngine.process(eq("modello4-pdf"), any(Context.class))).thenReturn(MINIMAL_HTML);
        lenient().when(templateEngine.process(eq("schedavaccinazione-pdf"), any(Context.class))).thenReturn(MINIMAL_HTML);
    }

    private Ordine buildOrdine() {
        Cliente cliente = new Cliente();
        cliente.setNome("Mario");
        cliente.setCognome("Rossi");
        cliente.setIndirizzo("Via Roma 1");
        cliente.setComune("Firenze");
        cliente.setProvincia("FI");
        cliente.setTelefono("055123456");

        Fornitore fornitore = new Fornitore();
        fornitore.setCodiceProvenienza("IT001");

        Animale animale = new Animale("Chianina", "Bianco", null);

        Locale locale = new Locale("Recinto 1");

        Lotto lotto = new Lotto();
        lotto.setAnimale(animale);
        lotto.setLocale(locale);
        lotto.setFornitore(fornitore);
        lotto.setDataDiNascita(LocalDate.of(2025, 1, 1));

        DettaglioOrdine dettaglio = new DettaglioOrdine();
        dettaglio.setLotto(lotto);
        dettaglio.setQuantita(2);
        dettaglio.setPeso(BigDecimal.TEN);
        dettaglio.setPrezzoUnitario(BigDecimal.valueOf(3.5));

        Ordine ordine = new Ordine();
        ordine.setId(1L);
        ordine.setData(LocalDate.now());
        ordine.setCliente(cliente);
        ordine.setDettagli(List.of(dettaglio));
        ordine.setNoteMangime(null);
        ordine.setNoteScatole(null);

        return ordine;
    }

    @Test
    void generaDocumentiVendita_modello4_generatesOnlyModello04() {
        DocumentiVenditaResult result = documentoService.generaDocumentiVendita(DocumentoType.MODELLO4, 1L);

        assertThat(result.getModello04()).isNotEmpty();
        assertThat(result.getSchedaVaccinazione()).isNull();
    }

    @Test
    void generaDocumentiVendita_schedaVaccinazione_generatesOnlySchedaVaccinazione() {
        DocumentiVenditaResult result = documentoService.generaDocumentiVendita(DocumentoType.SCHEDAVACCINAZIONE, 1L);

        assertThat(result.getModello04()).isNull();
        assertThat(result.getSchedaVaccinazione()).isNotEmpty();
    }

    @Test
    void generaDocumentiVendita_all_generatesBothDocuments() {
        DocumentiVenditaResult result = documentoService.generaDocumentiVendita(DocumentoType.ALL, 1L);

        assertThat(result.getModello04()).isNotEmpty();
        assertThat(result.getSchedaVaccinazione()).isNotEmpty();
    }
}
