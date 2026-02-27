package com.agricolacertini.application.model.dto.lotti;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LottoDtoMapperInput {
    private LocalDate dataDiNascita;
    private Integer quantitaIniziale;
    private Integer quantitaCorrente;
    private Integer numeroMorti;
    private BigDecimal prezzoUnitario;
}
