package com.agricolacertini.application.model.api.modello4;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Modello4UpdateRequest {
    @NotNull
    private LocalDate dataDocumento;
    @NotNull
    private String clienteNome;
    @NotNull
    private String clienteCognome;
    @NotNull
    private String clienteIndirizzo;
    @NotNull
    private String clienteComune;
    @NotNull
    private String clienteProvincia;
    @NotEmpty
    @Valid
    private List<Modello4RigaRequest> righe;
}