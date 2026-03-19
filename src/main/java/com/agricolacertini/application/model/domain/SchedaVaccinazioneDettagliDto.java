package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SchedaVaccinazioneDettagliDto {
    private int quantita;
    private String coloreAnimale;
    private String razzaAnimale;
    private String dataNascita;
    private String nomeLocale;
    private String codiceProvenienza;
    private BigDecimal prezzo;
    private BigDecimal peso;
    private BigDecimal totaleRiga;
}
