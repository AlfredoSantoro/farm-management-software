package com.agricolacertini.application.model.api.lotti;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LottiLocaleDTO {
    private Long idLotto;
    private Long idAnimale;
    private String razza;
    private String colore;
    private Long fornitoreId;
    private String codiceProvenienza;
    private LocalDate dataDiNascita;
    private BigDecimal prezzoUnitario;
    private Integer quantita;
}
