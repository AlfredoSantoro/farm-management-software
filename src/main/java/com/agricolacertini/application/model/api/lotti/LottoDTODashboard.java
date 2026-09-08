package com.agricolacertini.application.model.api.lotti;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LottoDTODashboard {
    private Long id;
    private Long animaleId;
    private String razza; // Per visualizzazione
    private String colore;
    private Long localeId;
    private String locale; // Per visualizzazione
    private Long fornitoreId;
    private String codiceProvenienza; // Per visualizzazione
    private LocalDate dataDiNascita;
    private Integer quantitaIniziale;
    private Integer quantitaCorrente;
    private Integer numeroMorti;
    private LocalDate dataMorte;
    private BigDecimal prezzoUnitario;
}
