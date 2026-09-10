package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.application.model.domain.*;
import com.agricolacertini.business.mapper.OrdineMapper;
import com.agricolacertini.persistence.entity.Cliente;
import com.agricolacertini.persistence.entity.DettaglioOrdine;
import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.repository.DettaglioOrdineRepository;
import com.agricolacertini.persistence.repository.Modello04Repository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.SchedaVaccinazioneRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdineServiceTest {

    @Mock
    private OrdineRepository ordineRepository;
    @Mock
    private DettaglioOrdineRepository dettaglioOrdineRepository;
    @Mock
    private Modello04Repository modello04Repository;
    @Mock
    private SchedaVaccinazioneRepository schedaVaccinazioneRepository;
    @Mock
    private OrdineMapper ordineMapper;
    @Mock
    private ClientService clientService;
    @Mock
    private LottoService lottoService;
    @Mock
    private DocumentoService documentoService;
    @Mock
    private Modello4Service modello4Service;

    @InjectMocks
    private OrdineService ordineService;

    private OrdineCreateRequest buildRequest(OrdineType orderType) {
        DettaglioOrdineRequest dettaglio = new DettaglioOrdineRequest();
        dettaglio.setIdLotto(10L);
        dettaglio.setQuantita(2);
        dettaglio.setPrezzoUnitario(5.0);
        dettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineCreateRequest request = new OrdineCreateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setOrderType(orderType);
        request.setSpesaMangime(BigDecimal.ZERO);
        request.setDettagli(List.of(dettaglio));
        return request;
    }

    private void stubClienteELotto() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
    }

    private void stubCommonCollaborators(OrdineType orderType) {
        stubClienteELotto();

        Ordine mappedOrdine = new Ordine();
        mappedOrdine.setOrderType(orderType);
        when(ordineMapper.toEntity(any(OrdineCreateRequest.class))).thenReturn(mappedOrdine);
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenReturn(new DettaglioOrdine());

        // simula l'assegnazione dell'id da parte del DB al salvataggio
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> {
            Ordine o = invocation.getArgument(0);
            o.setId(100L);
            return o;
        });
    }

    @Test
    void createOrdine_alDettaglio_generatesBothSalesDocuments() {
        stubCommonCollaborators(OrdineType.AL_DETTAGLIO);
        DocumentiVenditaResult documenti = new DocumentiVenditaResult(new byte[]{1, 2, 3}, new byte[]{4, 5, 6});
        when(documentoService.generaDocumentiVendita(DocumentoType.ALL, 100L)).thenReturn(documenti);

        OrdineCreateResponse response = ordineService.createOrdine(buildRequest(OrdineType.AL_DETTAGLIO));

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getOrderType()).isEqualTo(OrdineType.AL_DETTAGLIO);
        assertThat(response.getModello04()).isEqualTo(new byte[]{1, 2, 3});
        assertThat(response.getSchedaVaccinazione()).isEqualTo(new byte[]{4, 5, 6});
        verify(documentoService).generaDocumentiVendita(DocumentoType.ALL, 100L);
    }

    @Test
    void createOrdine_alDettaglio_createsModello4Independently() {
        stubCommonCollaborators(OrdineType.AL_DETTAGLIO);
        when(documentoService.generaDocumentiVendita(eq(DocumentoType.ALL), any()))
                .thenReturn(new DocumentiVenditaResult(new byte[]{1}, new byte[]{2}));

        ordineService.createOrdine(buildRequest(OrdineType.AL_DETTAGLIO));

        // il modello04 va creato come dominio indipendente, senza duplicare i dettagli ordine
        List<DettaglioOrdine> dettagli = ordineRepositorySavedOrdine();
        assertThat(dettagli).hasSize(1);
        verify(modello4Service).creaModello4(any(Ordine.class));
    }

    @Test
    void createOrdine_macellato_doesNotGenerateSalesDocuments() {
        stubCommonCollaborators(OrdineType.MACELLATO);

        OrdineCreateResponse response = ordineService.createOrdine(buildRequest(OrdineType.MACELLATO));

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getOrderType()).isEqualTo(OrdineType.MACELLATO);
        assertThat(response.getModello04()).isNull();
        assertThat(response.getSchedaVaccinazione()).isNull();
        verify(documentoService, never()).generaDocumentiVendita(any(), any());
    }

    @Test
    void createOrdine_macellato_doesNotCreateModello4() {
        stubCommonCollaborators(OrdineType.MACELLATO);

        ordineService.createOrdine(buildRequest(OrdineType.MACELLATO));

        List<DettaglioOrdine> dettagli = ordineRepositorySavedOrdine();
        assertThat(dettagli).hasSize(1);
        verify(modello4Service, never()).creaModello4(any());
    }

    private Ordine capturedSavedOrdine() {
        org.mockito.ArgumentCaptor<Ordine> captor = org.mockito.ArgumentCaptor.forClass(Ordine.class);
        verify(ordineRepository).save(captor.capture());
        return captor.getValue();
    }

    private List<DettaglioOrdine> ordineRepositorySavedOrdine() {
        return capturedSavedOrdine().getDettagli();
    }

    @Test
    void createOrdine_withSconto_subtractsDiscountFromTotale() {
        stubClienteELotto();
        Ordine mappedOrdine = new Ordine();
        mappedOrdine.setOrderType(OrdineType.MACELLATO);
        mappedOrdine.setSconto(new BigDecimal("3.00"));
        when(ordineMapper.toEntity(any(OrdineCreateRequest.class))).thenReturn(mappedOrdine);
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenReturn(new DettaglioOrdine());
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> {
            Ordine o = invocation.getArgument(0);
            o.setId(100L);
            return o;
        });

        // dettaglio: quantita 2 x prezzoUnitario 5.0 = 10.0, spesaMangime ZERO -> totale pre-sconto 10.0
        ordineService.createOrdine(buildRequest(OrdineType.MACELLATO));

        Ordine saved = capturedSavedOrdine();
        assertThat(saved.getSconto()).isEqualTo(new BigDecimal("3.00"));
        assertThat(saved.getTotale()).isEqualTo(7.0);
    }

    @Test
    void createOrdine_withoutSconto_totaleUnaffected() {
        stubCommonCollaborators(OrdineType.MACELLATO);

        ordineService.createOrdine(buildRequest(OrdineType.MACELLATO));

        Ordine saved = capturedSavedOrdine();
        assertThat(saved.getSconto()).isNull();
        assertThat(saved.getTotale()).isEqualTo(10.0);
    }

    @Test
    void createOrdine_withScontoExceedingTotale_throwsBadRequest() {
        stubClienteELotto();
        Ordine mappedOrdine = new Ordine();
        mappedOrdine.setOrderType(OrdineType.MACELLATO);
        mappedOrdine.setSconto(new BigDecimal("999.00")); // supera il totale (10.0) calcolato dai dettagli
        when(ordineMapper.toEntity(any(OrdineCreateRequest.class))).thenReturn(mappedOrdine);
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenReturn(new DettaglioOrdine());

        assertThatThrownBy(() -> ordineService.createOrdine(buildRequest(OrdineType.MACELLATO)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("sconto");
        verify(ordineRepository, never()).save(any());
    }

    @Test
    void updateOrdine_alDettaglio_updatesModello04AndRegeneratesDocumentWithoutDuplicatingDettagli() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5); // stock gia' scalato dalla riga ordine esistente (quantita 3)

        Ordine ordine = new Ordine();
        ordine.setId(50L);
        ordine.setOrderType(OrdineType.AL_DETTAGLIO);

        DettaglioOrdine ordineDet = new DettaglioOrdine();
        ordineDet.setId(1L);
        ordineDet.setLotto(lotto);
        ordineDet.setQuantita(3);
        ordine.addDettaglio(ordineDet);

        when(ordineRepository.findById(50L)).thenReturn(Optional.of(ordine));
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenAnswer(invocation -> {
            DettaglioOrdineRequest dto = invocation.getArgument(0);
            DettaglioOrdine det = new DettaglioOrdine();
            det.setQuantita(dto.getQuantita());
            det.setPeso(dto.getPeso() != null ? BigDecimal.valueOf(dto.getPeso()) : null);
            det.setPrezzoUnitario(BigDecimal.valueOf(dto.getPrezzoUnitario()));
            return det;
        });
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(documentoService.generaDocumentiVendita(DocumentoType.MODELLO4, 50L))
                .thenReturn(new DocumentiVenditaResult(new byte[]{9, 9}, null));

        DettaglioOrdineRequest nuovoDettaglio = new DettaglioOrdineRequest();
        nuovoDettaglio.setIdLotto(10L);
        nuovoDettaglio.setQuantita(2);
        nuovoDettaglio.setPrezzoUnitario(4.0);
        nuovoDettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setSpesaMangime(BigDecimal.ZERO);
        request.setDettagli(List.of(nuovoDettaglio));

        OrdineUpdateResponse response = ordineService.updateOrdine(50L, request);

        // lo stock e' ripristinato dalla vecchia riga (+3) e poi scalato per la nuova riga (-2): 5+3-2=6
        assertThat(lotto.getQuantitaCorrente()).isEqualTo(6);

        List<DettaglioOrdine> dettagliFinali = ordine.getDettagli();
        assertThat(dettagliFinali).hasSize(1);
        assertThat(dettagliFinali.get(0).getQuantita()).isEqualTo(2);

        // l'update aggiorna il modello04 esistente con i dati ordine correnti, senza duplicare i dettagli ordine
        verify(modello4Service).aggiornaModello4(ordine);

        assertThat(response.getId()).isEqualTo(50L);
        assertThat(response.getOrderType()).isEqualTo(OrdineType.AL_DETTAGLIO);
        assertThat(response.getModello04()).isEqualTo(new byte[]{9, 9});
        verify(documentoService).generaDocumentiVendita(DocumentoType.MODELLO4, 50L);
    }

    @Test
    void updateOrdine_macellato_doesNotGenerateModello04() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);

        Ordine ordine = new Ordine();
        ordine.setId(60L);
        ordine.setOrderType(OrdineType.MACELLATO);

        DettaglioOrdine ordineDet = new DettaglioOrdine();
        ordineDet.setId(1L);
        ordineDet.setLotto(lotto);
        ordineDet.setQuantita(3);
        ordine.addDettaglio(ordineDet);

        when(ordineRepository.findById(60L)).thenReturn(Optional.of(ordine));
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenAnswer(invocation -> {
            DettaglioOrdineRequest dto = invocation.getArgument(0);
            DettaglioOrdine det = new DettaglioOrdine();
            det.setQuantita(dto.getQuantita());
            det.setPeso(dto.getPeso() != null ? BigDecimal.valueOf(dto.getPeso()) : null);
            det.setPrezzoUnitario(BigDecimal.valueOf(dto.getPrezzoUnitario()));
            return det;
        });
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DettaglioOrdineRequest nuovoDettaglio = new DettaglioOrdineRequest();
        nuovoDettaglio.setIdLotto(10L);
        nuovoDettaglio.setQuantita(2);
        nuovoDettaglio.setPrezzoUnitario(4.0);
        nuovoDettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setSpesaMangime(BigDecimal.ZERO);
        request.setDettagli(List.of(nuovoDettaglio));

        OrdineUpdateResponse response = ordineService.updateOrdine(60L, request);

        assertThat(response.getModello04()).isNull();
        verify(documentoService, never()).generaDocumentiVendita(any(), any());
        verify(modello4Service, never()).aggiornaModello4(any());
    }

    private void stubUpdateOrdineFromDtoCopyingSconto() {
        doAnswer(invocation -> {
            OrdineUpdateRequest dto = invocation.getArgument(0);
            Ordine target = invocation.getArgument(1);
            if (dto.getSconto() != null) {
                target.setSconto(dto.getSconto());
            }
            return null;
        }).when(ordineMapper).updateOrdineFromDto(any(OrdineUpdateRequest.class), any(Ordine.class));
    }

    @Test
    void updateOrdine_withNewSconto_subtractsDiscountFromTotale() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);

        Ordine ordine = new Ordine();
        ordine.setId(70L);
        ordine.setOrderType(OrdineType.MACELLATO);

        when(ordineRepository.findById(70L)).thenReturn(Optional.of(ordine));
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenAnswer(invocation -> {
            DettaglioOrdineRequest dto = invocation.getArgument(0);
            DettaglioOrdine det = new DettaglioOrdine();
            det.setQuantita(dto.getQuantita());
            det.setPrezzoUnitario(BigDecimal.valueOf(dto.getPrezzoUnitario()));
            return det;
        });
        stubUpdateOrdineFromDtoCopyingSconto();
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DettaglioOrdineRequest dettaglio = new DettaglioOrdineRequest();
        dettaglio.setIdLotto(10L);
        dettaglio.setQuantita(2);
        dettaglio.setPrezzoUnitario(5.0);
        dettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setSpesaMangime(BigDecimal.ZERO);
        request.setSconto(new BigDecimal("4.00"));
        request.setDettagli(List.of(dettaglio));

        ordineService.updateOrdine(70L, request);

        // dettaglio: quantita 2 x prezzoUnitario 5.0 = 10.0, sconto 4.0 -> totale 6.0
        assertThat(ordine.getSconto()).isEqualTo(new BigDecimal("4.00"));
        assertThat(ordine.getTotale()).isEqualTo(6.0);
    }

    @Test
    void updateOrdine_withoutScontoInRequest_preservesExistingSconto() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);

        Ordine ordine = new Ordine();
        ordine.setId(71L);
        ordine.setOrderType(OrdineType.MACELLATO);
        ordine.setSconto(new BigDecimal("2.00")); // sconto gia' presente sull'ordine esistente

        when(ordineRepository.findById(71L)).thenReturn(Optional.of(ordine));
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenAnswer(invocation -> {
            DettaglioOrdineRequest dto = invocation.getArgument(0);
            DettaglioOrdine det = new DettaglioOrdine();
            det.setQuantita(dto.getQuantita());
            det.setPrezzoUnitario(BigDecimal.valueOf(dto.getPrezzoUnitario()));
            return det;
        });
        // simula la semantica reale del mapper (NullValuePropertyMappingStrategy.IGNORE):
        // uno sconto assente nella request non azzera quello gia' persistito
        stubUpdateOrdineFromDtoCopyingSconto();
        when(ordineRepository.save(any(Ordine.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DettaglioOrdineRequest dettaglio = new DettaglioOrdineRequest();
        dettaglio.setIdLotto(10L);
        dettaglio.setQuantita(2);
        dettaglio.setPrezzoUnitario(5.0);
        dettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setSpesaMangime(BigDecimal.ZERO);
        // sconto non impostato nella request (null)
        request.setDettagli(List.of(dettaglio));

        ordineService.updateOrdine(71L, request);

        assertThat(ordine.getSconto()).isEqualTo(new BigDecimal("2.00"));
        assertThat(ordine.getTotale()).isEqualTo(8.0); // 10.0 - 2.0
    }

    @Test
    void updateOrdine_withScontoExceedingTotale_throwsBadRequest() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);

        Ordine ordine = new Ordine();
        ordine.setId(72L);
        ordine.setOrderType(OrdineType.MACELLATO);

        when(ordineRepository.findById(72L)).thenReturn(Optional.of(ordine));
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));
        when(ordineMapper.toDettaglioEntity(any(DettaglioOrdineRequest.class))).thenAnswer(invocation -> {
            DettaglioOrdineRequest dto = invocation.getArgument(0);
            DettaglioOrdine det = new DettaglioOrdine();
            det.setQuantita(dto.getQuantita());
            det.setPrezzoUnitario(BigDecimal.valueOf(dto.getPrezzoUnitario()));
            return det;
        });
        stubUpdateOrdineFromDtoCopyingSconto();

        DettaglioOrdineRequest dettaglio = new DettaglioOrdineRequest();
        dettaglio.setIdLotto(10L);
        dettaglio.setQuantita(2);
        dettaglio.setPrezzoUnitario(5.0);
        dettaglio.setVenditaType(VenditaType.PER_UNITA);

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setStato(StatoOrdine.CONFERMATO);
        request.setSpesaMangime(BigDecimal.ZERO);
        request.setSconto(new BigDecimal("999.00")); // supera il totale (10.0) calcolato dai dettagli
        request.setDettagli(List.of(dettaglio));

        assertThatThrownBy(() -> ordineService.updateOrdine(72L, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("sconto");
        verify(ordineRepository, never()).save(any());
    }
}
