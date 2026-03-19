package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Scatole {
    private int quantita;
    private BigDecimal prezzoUnitario;
    private BigDecimal totale;
}