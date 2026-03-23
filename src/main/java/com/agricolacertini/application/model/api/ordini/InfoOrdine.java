package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.OrdineType;
import lombok.*;

import java.time.LocalDate;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InfoOrdine {
    private Long id;
    private LocalDate data;
    private String nomeCompletoCliente;
    private String indirizzoCliente;
    private OrdineType stato;
    private Double totale;
}
