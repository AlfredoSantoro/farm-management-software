package com.agricolacertini.application.model.api.modello4;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Modello4RigaRequest {
    @NotNull
    private Long id;
    @NotNull
    private String specie;
    private String contenitori;
    @NotNull
    private Integer quantita;
    @NotNull
    private String codiciDiProvenienza;
}