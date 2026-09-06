package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.ordini.DettaglioOrdineRequest;
import com.agricolacertini.application.model.api.ordini.OrdineCreateRequest;
import com.agricolacertini.application.model.api.ordini.OrdineCreateResponse;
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
    void createOrdine_macellato_doesNotGenerateSalesDocuments() {
        stubCommonCollaborators(OrdineType.MACELLATO);

        OrdineCreateResponse response = ordineService.createOrdine(buildRequest(OrdineType.MACELLATO));

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getOrderType()).isEqualTo(OrdineType.MACELLATO);
        assertThat(response.getModello04()).isNull();
        assertThat(response.getSchedaVaccinazione()).isNull();
        verify(documentoService, never()).generaDocumentiVendita(any(), any());
    }
}
