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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrdineRepository ordineRepository;
    private final DettaglioOrdineRepository dettaglioOrdineRepository;
    private final LottoRepository lottoRepository;

    @Transactional(readOnly = true)
    public ReportResponse generaReport(ReportRequest request) {
        Periodo periodo = risolviPeriodo(request);

        OrdineReportSummaryProjection summary = ordineRepository.getReportSummary(
                StatoOrdine.VENDUTO, periodo.dataInizio(), periodo.dataFine());
        List<RazzaVenditaProjection> venditeByRazza = dettaglioOrdineRepository.sumVenditeByRazza(
                StatoOrdine.VENDUTO, periodo.dataInizio(), periodo.dataFine());
        List<RazzaMorteProjection> mortiByRazza = lottoRepository.sumMortiByRazza(
                periodo.dataInizio(), periodo.dataFine());

        Map<String, RazzaVenditaDettaglio> dettaglioRazzeVendute = mapVenditeByRazza(venditeByRazza);
        Map<String, RazzaMorteDettaglio> dettaglioRazzeMorte = mapMortiByRazza(mortiByRazza);

        BigDecimal totaleVenditeOrdine = dettaglioRazzeVendute.values().stream()
                .map(RazzaVenditaDettaglio::getTotale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totaleAnimaliVenduti = dettaglioRazzeVendute.values().stream()
                .mapToInt(RazzaVenditaDettaglio::getQuantita)
                .sum();

        int totaleMorti = dettaglioRazzeMorte.values().stream()
                .mapToInt(RazzaMorteDettaglio::getNumeroMorti)
                .sum();

        ReportResponse response = new ReportResponse();
        response.setTotaleVenditeOrdine(totaleVenditeOrdine);
        response.setTotaleVenditeMangime(summary.getTotaleSpesaMangime());
        response.setTotaleVenditeScatole(summary.getTotaleSpesaScatole());
        response.setNumeroDiOrdiniEffettuati(summary.getNumeroOrdini());
        response.setTotaleAnimaliVenduti(totaleAnimaliVenduti);
        response.setTotaleMorti(totaleMorti);
        response.setDettaglioRazzeVendute(dettaglioRazzeVendute);
        response.setDettaglioRazzeMorte(dettaglioRazzeMorte);
        return response;
    }

    private Map<String, RazzaVenditaDettaglio> mapVenditeByRazza(List<RazzaVenditaProjection> venditeByRazza) {
        Map<String, RazzaVenditaDettaglio> dettaglioRazzeVendute = new LinkedHashMap<>();
        venditeByRazza.forEach(p -> dettaglioRazzeVendute.put(p.getRazza(), new RazzaVenditaDettaglio(
                p.getQuantita() != null ? p.getQuantita().intValue() : 0,
                p.getTotale() != null ? p.getTotale() : BigDecimal.ZERO)));
        return dettaglioRazzeVendute;
    }

    private Map<String, RazzaMorteDettaglio> mapMortiByRazza(List<RazzaMorteProjection> mortiByRazza) {
        return mortiByRazza.stream()
                .collect(Collectors.groupingBy(
                        RazzaMorteProjection::getRazza,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), this::aggregaMortiRazza)));
    }

    private RazzaMorteDettaglio aggregaMortiRazza(List<RazzaMorteProjection> righeRazza) {
        int numeroMorti = righeRazza.stream()
                .mapToInt(p -> p.getNumeroMorti() != null ? p.getNumeroMorti().intValue() : 0)
                .sum();
        String locali = righeRazza.stream()
                .map(RazzaMorteProjection::getLocaleNome)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
        return new RazzaMorteDettaglio(numeroMorti, locali);
    }

    private Periodo risolviPeriodo(ReportRequest request) {
        if (request == null || request.getTipo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il tipo di report è obbligatorio (GIORNALIERO o MENSILE)");
        }
        return request.getTipo() == ReportType.GIORNALIERO
                ? risolviPeriodoGiornaliero(request)
                : risolviPeriodoMensile(request);
    }

    private Periodo risolviPeriodoGiornaliero(ReportRequest request) {
        if (request.getData() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La data è obbligatoria per un report giornaliero");
        }
        return new Periodo(request.getData(), request.getData());
    }

    private Periodo risolviPeriodoMensile(ReportRequest request) {
        if (request.getMese() == null || request.getAnno() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mese e anno sono obbligatori per un report mensile");
        }
        if (request.getAnno() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Anno non valido");
        }
        try {
            YearMonth yearMonth = YearMonth.of(request.getAnno(), request.getMese());
            return new Periodo(yearMonth.atDay(1), yearMonth.atEndOfMonth());
        } catch (DateTimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mese non valido: deve essere compreso tra 1 e 12");
        }
    }

    private record Periodo(LocalDate dataInizio, LocalDate dataFine) {
    }
}