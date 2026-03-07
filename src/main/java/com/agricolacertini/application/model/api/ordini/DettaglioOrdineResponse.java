package com.agricolacertini.application.model.api.ordini;

import lombok.*;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DettaglioOrdineResponse {
    private Long id;
    private Long idLotto;
    private Integer quantita;
    private BigDecimal peso;
    private BigDecimal prezzoUnitario;
    private String note;
}