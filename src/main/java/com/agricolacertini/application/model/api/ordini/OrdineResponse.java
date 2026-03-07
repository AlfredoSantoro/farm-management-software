package com.agricolacertini.application.model.api.ordini;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdineResponse {
    private Long id;
    private LocalDate data;
    private Long idCliente;
    private String stato;
    private String noteOrdine;
    private String noteScatole;
    private String noteMangime;
    private BigDecimal spesaScatole;
    private BigDecimal spesaMangime;
    private BigDecimal totale;
    private List<DettaglioOrdineResponse> dettagli;
    // flag/info documenti associati
    private Boolean hasModello04;
    private Boolean hasSchedaVaccinazione;
}
