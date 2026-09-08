package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.report.RazzaMorteDettaglio;
import com.agricolacertini.application.model.api.report.RazzaVenditaDettaglio;
import com.agricolacertini.application.model.api.report.ReportRequest;
import com.agricolacertini.application.model.api.report.ReportResponse;
import com.agricolacertini.application.model.domain.ReportType;
import com.agricolacertini.application.model.domain.StatoOrdine;
import com.agricolacertini.persistence.repository.DettaglioOrdineRepository;
import com.agricolacertini.persistence.repository.LottoRepository;
import com.agricolacertini.persistence.repository.OrdineRepository;
import com.agricolacertini.persistence.repository.projection.OrdineReportSummaryProjection;
import com.agricolacertini.persistence.repository.projection.RazzaMorteProjection;
import com.agricolacertini.persistence.repository.projection.RazzaVenditaProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private OrdineRepository ordineRepository;
    @Mock
    private DettaglioOrdineRepository dettaglioOrdineRepository;
    @Mock
    private LottoRepository lottoRepository;

    @InjectMocks
    private ReportService reportService;

    private OrdineReportSummaryProjection summary(long numeroOrdini, String spesaMangime, String spesaScatole) {
        OrdineReportSummaryProjection projection = mock(OrdineReportSummaryProjection.class);
        when(projection.getNumeroOrdini()).thenReturn(numeroOrdini);
        when(projection.getTotaleSpesaMangime()).thenReturn(new BigDecimal(spesaMangime));
        when(projection.getTotaleSpesaScatole()).thenReturn(new BigDecimal(spesaScatole));
        return projection;
    }

    private RazzaVenditaProjection vendita(String razza, long quantita, String totale) {
        RazzaVenditaProjection projection = mock(RazzaVenditaProjection.class);
        when(projection.getRazza()).thenReturn(razza);
        when(projection.getQuantita()).thenReturn(quantita);
        when(projection.getTotale()).thenReturn(new BigDecimal(totale));
        return projection;
    }

    private RazzaMorteProjection morte(String razza, String locale, long numeroMorti) {
        RazzaMorteProjection projection = mock(RazzaMorteProjection.class);
        when(projection.getRazza()).thenReturn(razza);
        when(projection.getLocaleNome()).thenReturn(locale);
        when(projection.getNumeroMorti()).thenReturn(numeroMorti);
        return projection;
    }

    @Test
    void generaReport_giornaliero_aggregatesSummaryAndBreedDetails() {
        LocalDate data = LocalDate.of(2026, 3, 15);
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.GIORNALIERO);
        request.setData(data);

        OrdineReportSummaryProjection summaryProjection = summary(3, "50.00", "20.00");
        List<RazzaVenditaProjection> venditeProjections = List.of(
                vendita("Pollo", 100, "500.00"),
                vendita("Gallina", 50, "300.00"));
        List<RazzaMorteProjection> mortiProjections = List.of(morte("Pollo", "Locale A", 10));

        when(ordineRepository.getReportSummary(StatoOrdine.VENDUTO, data, data))
                .thenReturn(summaryProjection);
        when(dettaglioOrdineRepository.sumVenditeByRazza(StatoOrdine.VENDUTO, data, data))
                .thenReturn(venditeProjections);
        when(lottoRepository.sumMortiByRazza(data, data))
                .thenReturn(mortiProjections);

        ReportResponse response = reportService.generaReport(request);

        assertThat(response.getNumeroDiOrdiniEffettuati()).isEqualTo(3L);
        assertThat(response.getTotaleVenditeMangime()).isEqualByComparingTo("50.00");
        assertThat(response.getTotaleVenditeScatole()).isEqualByComparingTo("20.00");
        assertThat(response.getTotaleVenditeOrdine()).isEqualByComparingTo("800.00");
        assertThat(response.getTotaleAnimaliVenduti()).isEqualTo(150);
        assertThat(response.getTotaleMorti()).isEqualTo(10);

        assertThat(response.getDettaglioRazzeVendute()).containsOnlyKeys("Pollo", "Gallina");
        RazzaVenditaDettaglio pollo = response.getDettaglioRazzeVendute().get("Pollo");
        assertThat(pollo.getQuantita()).isEqualTo(100);
        assertThat(pollo.getTotale()).isEqualByComparingTo("500.00");

        assertThat(response.getDettaglioRazzeMorte()).containsOnlyKeys("Pollo");
        RazzaMorteDettaglio polloMorte = response.getDettaglioRazzeMorte().get("Pollo");
        assertThat(polloMorte.getNumeroMorti()).isEqualTo(10);
        assertThat(polloMorte.getLocale()).isEqualTo("Locale A");
    }

    @Test
    void generaReport_mensile_computesFirstAndLastDayOfMonth() {
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.MENSILE);
        request.setMese(2);
        request.setAnno(2024); // leap year, February has 29 days

        LocalDate primoGiorno = LocalDate.of(2024, 2, 1);
        LocalDate ultimoGiorno = LocalDate.of(2024, 2, 29);
        OrdineReportSummaryProjection summaryProjection = summary(0, "0", "0");

        when(ordineRepository.getReportSummary(eq(StatoOrdine.VENDUTO), eq(primoGiorno), eq(ultimoGiorno)))
                .thenReturn(summaryProjection);
        when(dettaglioOrdineRepository.sumVenditeByRazza(eq(StatoOrdine.VENDUTO), eq(primoGiorno), eq(ultimoGiorno)))
                .thenReturn(List.of());
        when(lottoRepository.sumMortiByRazza(eq(primoGiorno), eq(ultimoGiorno)))
                .thenReturn(List.of());

        reportService.generaReport(request);

        verify(ordineRepository).getReportSummary(StatoOrdine.VENDUTO, primoGiorno, ultimoGiorno);
        verify(dettaglioOrdineRepository).sumVenditeByRazza(StatoOrdine.VENDUTO, primoGiorno, ultimoGiorno);
        verify(lottoRepository).sumMortiByRazza(primoGiorno, ultimoGiorno);
    }

    @Test
    void generaReport_periodoSenzaDati_returnsZeroedResponse() {
        LocalDate data = LocalDate.of(2026, 1, 1);
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.GIORNALIERO);
        request.setData(data);

        OrdineReportSummaryProjection summaryProjection = summary(0, "0", "0");
        when(ordineRepository.getReportSummary(any(), any(), any())).thenReturn(summaryProjection);
        when(dettaglioOrdineRepository.sumVenditeByRazza(any(), any(), any())).thenReturn(List.of());
        when(lottoRepository.sumMortiByRazza(any(), any())).thenReturn(List.of());

        ReportResponse response = reportService.generaReport(request);

        assertThat(response.getNumeroDiOrdiniEffettuati()).isZero();
        assertThat(response.getTotaleVenditeOrdine()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getTotaleVenditeMangime()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getTotaleVenditeScatole()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getTotaleAnimaliVenduti()).isZero();
        assertThat(response.getTotaleMorti()).isZero();
        assertThat(response.getDettaglioRazzeVendute()).isEmpty();
        assertThat(response.getDettaglioRazzeMorte()).isEmpty();
    }

    @Test
    void generaReport_multipleLocaliPerRazza_aggregatesDeathsAndJoinsLocali() {
        LocalDate data = LocalDate.of(2026, 5, 1);
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.GIORNALIERO);
        request.setData(data);

        OrdineReportSummaryProjection summaryProjection = summary(0, "0", "0");
        List<RazzaMorteProjection> mortiProjections = List.of(
                morte("Pollo", "Locale A", 4),
                morte("Pollo", "Locale B", 6));
        when(ordineRepository.getReportSummary(any(), any(), any())).thenReturn(summaryProjection);
        when(dettaglioOrdineRepository.sumVenditeByRazza(any(), any(), any())).thenReturn(List.of());
        when(lottoRepository.sumMortiByRazza(any(), any())).thenReturn(mortiProjections);

        ReportResponse response = reportService.generaReport(request);

        assertThat(response.getTotaleMorti()).isEqualTo(10);
        RazzaMorteDettaglio pollo = response.getDettaglioRazzeMorte().get("Pollo");
        assertThat(pollo.getNumeroMorti()).isEqualTo(10);
        assertThat(pollo.getLocale()).isEqualTo("Locale A, Locale B");
    }

    @Test
    void generaReport_tipoMancante_throwsBadRequest() {
        ReportRequest request = new ReportRequest();

        assertThatThrownBy(() -> reportService.generaReport(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("tipo di report");
    }

    @Test
    void generaReport_giornaliero_senzaData_throwsBadRequest() {
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.GIORNALIERO);

        assertThatThrownBy(() -> reportService.generaReport(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("data");
    }

    @Test
    void generaReport_mensile_senzaMeseOAnno_throwsBadRequest() {
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.MENSILE);
        request.setAnno(2026);

        assertThatThrownBy(() -> reportService.generaReport(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Mese e anno");
    }

    @Test
    void generaReport_mensile_meseNonValido_throwsBadRequest() {
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.MENSILE);
        request.setMese(13);
        request.setAnno(2026);

        assertThatThrownBy(() -> reportService.generaReport(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Mese non valido");
    }

    @Test
    void generaReport_mensile_annoNonValido_throwsBadRequest() {
        ReportRequest request = new ReportRequest();
        request.setTipo(ReportType.MENSILE);
        request.setMese(5);
        request.setAnno(-1);

        assertThatThrownBy(() -> reportService.generaReport(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Anno non valido");
    }
}