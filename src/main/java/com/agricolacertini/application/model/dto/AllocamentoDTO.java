package com.agricolacertini.application.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AllocamentoDTO {
    private Long id;
    private Long animaleId;
    private String nomeRazza; // Per visualizzazione
    private Long localeId;
    private String nomeLocale; // Per visualizzazione
    private Long fornitoreId;
    private String codiceProvenienza; // Per visualizzazione
    private LocalDate dataDiNascita;
    private Integer quantita;
    private BigDecimal prezzo;
}
