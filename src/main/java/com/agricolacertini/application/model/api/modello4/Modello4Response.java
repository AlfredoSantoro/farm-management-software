package com.agricolacertini.application.model.api.modello4;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Modello4Response {
    private LocalDate dataDocumento;
    private String clienteNome;
    private String clienteCognome;
    private String clienteIndirizzo;
    private String clienteComune;
    private String clienteProvincia;
    private List<Modello4RigaResponse> righe;
}