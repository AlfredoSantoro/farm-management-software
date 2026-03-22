package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Modello4DTO {
    private Long progressivo;
    private Long serie;
    private Long riferimentoOrdine;
    private String dataOrdine;
    private String indirizzoCliente;
    private String nomeCompletoCliente;
    private String comuneCliente;
    private List<Modello4RigheAnimaliDto> righeAnimali;
}
