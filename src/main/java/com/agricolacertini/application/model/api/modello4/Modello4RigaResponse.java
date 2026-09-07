package com.agricolacertini.application.model.api.modello4;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Modello4RigaResponse {
    private Long id;
    private String specie;
    private String contenitori;
    private Integer quantita;
    private String codiciDiProvenienza;
}