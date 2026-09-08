package com.agricolacertini.application.model.api.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RazzaVenditaDettaglio {
    private Integer quantita;
    private BigDecimal totale;
}