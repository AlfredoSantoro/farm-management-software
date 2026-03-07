package com.agricolacertini.application.model.api.ordini;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdineListItemResponse {
    private Long id;
    private LocalDate data;
    private Long idCliente;
    private String stato;
    private BigDecimal totale;
    private Boolean hasModello04;
    private Boolean hasSchedaVaccinazione;
}
