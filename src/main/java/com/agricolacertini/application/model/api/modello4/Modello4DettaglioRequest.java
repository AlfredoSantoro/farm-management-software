package com.agricolacertini.application.model.api.modello4;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Modello4DettaglioRequest {
    @NotNull
    private Long id;
    @NotNull
    private String specie;
    @NotNull
    private Integer quantita;
    private String contenitori;
    @NotNull
    private String codiceProvenienza;
}
