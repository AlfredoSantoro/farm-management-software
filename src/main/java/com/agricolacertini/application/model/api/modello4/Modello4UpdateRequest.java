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
    private Long idOrdine;
    @NotNull
    private LocalDate data;
    @NotNull
    private String nomeCliente;
    @NotNull
    private String cognomeCliente;
    @NotNull
    private String indirizzoCliente;
    @NotNull
    private String comuneCliente;
    @NotNull
    private String provinciaCliente;
    @NotEmpty
    @Valid
    private List<Modello4DettaglioRequest> dettagli;
}
