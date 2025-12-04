package com.agricolacertini.application.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LottoDTO {
    private Long id;
    private Long tipoAnimaleId;
    private String razza; // Per visualizzazione
    private Long localeId;
    private String locale; // Per visualizzazione
    private Long fornitoreId;
    private String codiceProvenienza; // Per visualizzazione
    private LocalDate dataDiNascita;
    private Integer quantita;
    private BigDecimal prezzoUnitario;
}
