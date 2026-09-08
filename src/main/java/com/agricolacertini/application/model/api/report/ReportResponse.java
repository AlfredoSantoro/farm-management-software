package com.agricolacertini.application.model.api.report;

import lombok.Data;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class ReportResponse {
    private BigDecimal totaleVenditeOrdine = BigDecimal.ZERO;
    private BigDecimal totaleVenditeMangime = BigDecimal.ZERO;
    private BigDecimal totaleVenditeScatole = BigDecimal.ZERO;
    private Long numeroDiOrdiniEffettuati = 0L;
    private Integer totaleAnimaliVenduti = 0;
    private Integer totaleMorti = 0;
    private Map<String, RazzaVenditaDettaglio> dettaglioRazzeVendute = new LinkedHashMap<>();
    private Map<String, RazzaMorteDettaglio> dettaglioRazzeMorte = new LinkedHashMap<>();
}