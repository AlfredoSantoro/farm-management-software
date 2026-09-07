package com.agricolacertini.business.service;

import com.agricolacertini.application.model.domain.DocumentiVenditaResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.application.model.domain.Modello4DTO;
import com.agricolacertini.application.model.domain.SchedaVaccinazioneDto;
import com.agricolacertini.business.exception.Modello4NotFoundException;
import com.agricolacertini.persistence.entity.*;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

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
        lenient().when(ordineService.findById(1L)).thenReturn(ordine);

        lenient().when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> {
            Modello04 m = invocation.getArgument(0);
            if (m.getProgressivo() == null) {
                m.setProgressivo(1L);
            }
            return m;
        });
        lenient().when(schedaVaccinazioneRepository.save(any(SchedaVaccinazione.class))).thenAnswer(invocation -> {
            SchedaVaccinazione s = invocation.getArgument(0);
            if (s.getId() == null) {
                s.setId(1L);
            }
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

        DettaglioOrdine dettaglioOrdine = new DettaglioOrdine();
        dettaglioOrdine.setLotto(lotto);
        dettaglioOrdine.setQuantita(2);
        dettaglioOrdine.setPeso(BigDecimal.TEN);
        dettaglioOrdine.setPrezzoUnitario(BigDecimal.valueOf(3.5));

        Ordine ordine = new Ordine();
        ordine.setId(1L);
        ordine.setData(LocalDate.now());
        ordine.setCliente(cliente);
        ordine.setDettagli(List.of(dettaglioOrdine));
        ordine.setNoteMangime(null);
        ordine.setNoteScatole(null);

        return ordine;
    }

    /**
     * Modello04 "gia' esistente", come se fosse stato creato in precedenza da Modello4Service: ha header e
     * righe proprie, indipendenti dai dettagli dell'ordine.
     */
    private Modello04 buildModello04ConRighe() {
        Modello04 modello4 = new Modello04();
        modello4.setProgressivo(9L);
        modello4.setDataDocumento(LocalDate.of(2025, 6, 1));
        modello4.setClienteNome("Giulia");
        modello4.setClienteCognome("Bianchi");
        modello4.setClienteIndirizzo("Via Modello 4");
        modello4.setClienteComune("Siena");
        modello4.setClienteProvincia("SI");
        modello4.setOrdine(buildOrdine());

        Modello4Riga riga = new Modello4Riga();
        riga.setSpecie("Chianina");
        riga.setQuantita(9);
        riga.setCodiciDiProvenienza("IT999");
        modello4.addRiga(riga);

        return modello4;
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

    @Test
    void generaDocumentiVendita_modello4_usesModello04EntityDataNotOrdineDettagli() {
        Modello04 esistente = buildModello04ConRighe();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

        documentoService.generaDocumentiVendita(DocumentoType.MODELLO4, 1L);

        verify(templateEngine).process(eq("modello4-pdf"), contextCaptor.capture());
        Modello4DTO modello4 = (Modello4DTO) contextCaptor.getValue().getVariable("modello4");
        // il modello04 deve riflettere i dati dell'entita' Modello04/Modello4Riga, non l'ordine/dettagli (quantita 2)
        assertThat(modello4.getNomeCompletoCliente()).isEqualTo("Giulia Bianchi");
        assertThat(modello4.getComuneCliente()).isEqualTo("Siena");
        assertThat(modello4.getRigheAnimali()).hasSize(1);
        assertThat(modello4.getRigheAnimali().get(0).getQuantita()).isEqualTo(9);
        assertThat(modello4.getRigheAnimali().get(0).getCodiceProvenienza()).isEqualTo("IT999");
    }

    @Test
    void generaDocumentiVendita_schedaVaccinazione_usesOrdineDettagli() {
        ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

        documentoService.generaDocumentiVendita(DocumentoType.SCHEDAVACCINAZIONE, 1L);

        verify(templateEngine).process(eq("schedavaccinazione-pdf"), contextCaptor.capture());
        SchedaVaccinazioneDto scheda = (SchedaVaccinazioneDto) contextCaptor.getValue().getVariable("ordine");
        assertThat(scheda.getDettagli()).hasSize(1);
        assertThat(scheda.getDettagli().get(0).getQuantita()).isEqualTo(2);
    }

    @Test
    void generaDocumentiVendita_modello4_reusesExistingRecordInsteadOfCreatingNew() {
        Modello04 esistente = buildModello04ConRighe();
        esistente.setNomeFile("vecchio.pdf");
        esistente.setBlobName("vendite/2025/vecchio.pdf");
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(modello04Repository.save(any(Modello04.class))).thenAnswer(invocation -> invocation.getArgument(0));

        documentoService.generaDocumentiVendita(DocumentoType.MODELLO4, 1L);

        ArgumentCaptor<Modello04> captor = ArgumentCaptor.forClass(Modello04.class);
        verify(modello04Repository).save(captor.capture());
        Modello04 salvato = captor.getValue();
        assertThat(salvato.getProgressivo()).isEqualTo(9L);
        assertThat(salvato.getBlobName()).isEqualTo("vendite/2025/vecchio.pdf");
        assertThat(salvato.getNomeFile()).isNotEqualTo("vecchio.pdf");
        // header e righe non vengono toccati dalla generazione del documento
        assertThat(salvato.getClienteNome()).isEqualTo("Giulia");
        assertThat(salvato.getRighe()).hasSize(1);
    }

    @Test
    void generaDocumentiVendita_schedaVaccinazione_reusesExistingRecordInsteadOfCreatingNew() {
        SchedaVaccinazione esistente = new SchedaVaccinazione();
        esistente.setId(7L);
        esistente.setNomeFile("vecchia.pdf");
        esistente.setBlobName("vendite/2025/vecchia.pdf");
        when(schedaVaccinazioneRepository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        when(schedaVaccinazioneRepository.save(any(SchedaVaccinazione.class))).thenAnswer(invocation -> invocation.getArgument(0));

        documentoService.generaDocumentiVendita(DocumentoType.SCHEDAVACCINAZIONE, 1L);

        ArgumentCaptor<SchedaVaccinazione> captor = ArgumentCaptor.forClass(SchedaVaccinazione.class);
        verify(schedaVaccinazioneRepository).save(captor.capture());
        SchedaVaccinazione salvata = captor.getValue();
        assertThat(salvata.getId()).isEqualTo(7L);
        assertThat(salvata.getBlobName()).isEqualTo("vendite/2025/vecchia.pdf");
        assertThat(salvata.getNomeFile()).isNotEqualTo("vecchia.pdf");
    }

    @Test
    void generaPdfModello4Esistente_existingModello4_returnsPdfBuiltFromEntityData() {
        Modello04 esistente = buildModello04ConRighe();
        when(modello04Repository.findByOrdineId(1L)).thenReturn(Optional.of(esistente));
        ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

        byte[] pdf = documentoService.generaPdfModello4Esistente(1L);

        assertThat(pdf).isNotEmpty();
        verify(templateEngine).process(eq("modello4-pdf"), contextCaptor.capture());
        Modello4DTO modello4 = (Modello4DTO) contextCaptor.getValue().getVariable("modello4");
        assertThat(modello4.getNomeCompletoCliente()).isEqualTo("Giulia Bianchi");
        assertThat(modello4.getComuneCliente()).isEqualTo("Siena");
        assertThat(modello4.getRigheAnimali()).hasSize(1);
        assertThat(modello4.getRigheAnimali().get(0).getQuantita()).isEqualTo(9);
        assertThat(modello4.getRigheAnimali().get(0).getCodiceProvenienza()).isEqualTo("IT999");
        // nessun record viene creato o aggiornato: e' solo una rigenerazione del pdf dai dati esistenti
        verify(modello04Repository, never()).save(any(Modello04.class));
        verify(ordineService, never()).findById(any());
    }

    @Test
    void generaPdfModello4Esistente_missingModello4_throwsModello4NotFoundException() {
        when(modello04Repository.findByOrdineId(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentoService.generaPdfModello4Esistente(42L))
                .isInstanceOf(Modello4NotFoundException.class);

        verify(templateEngine, never()).process(anyString(), any(Context.class));
    }
}
