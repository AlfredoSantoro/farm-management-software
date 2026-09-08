package com.agricolacertini.application.model.api.lotti;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LottoDTOUserUpdate {
    private Long animaleId;
    private Long localeId;
    private Long fornitoreId;
    private LocalDate dataDiNascita;
    private Integer quantitaIniziale;
    private Integer quantitaCorrente;
    private Integer numeroMorti;
    private LocalDate dataMorte;
    private BigDecimal prezzoUnitario;
}
