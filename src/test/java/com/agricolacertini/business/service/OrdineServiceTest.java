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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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

    private void stubCommonCollaborators(OrdineType orderType) {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        when(clientService.findById(1L)).thenReturn(Optional.of(cliente));

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(5);
        when(lottoService.getById(10L)).thenReturn(Optional.of(lotto));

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

    private List<DettaglioOrdine> ordineRepositorySavedOrdine() {
        org.mockito.ArgumentCaptor<Ordine> captor = org.mockito.ArgumentCaptor.forClass(Ordine.class);
        verify(ordineRepository).save(captor.capture());
        return captor.getValue().getDettagli();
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
}
