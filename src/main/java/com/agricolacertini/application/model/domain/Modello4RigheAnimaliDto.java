package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Modello4RigheAnimaliDto {
    private String specie;
    private int quantita;
    private String codiceProvenienza;
    private String contenitori;
}
