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
    private String clienteInfo; // nome + cognome + indirizzo
    private String noteOrdine;
    private String noteScatole;
    private String noteMangime;
    private BigDecimal totaleScatole;
    private BigDecimal totaleMangime;
    private BigDecimal totaleOrdine;
    private List<DettaglioOrdineResponse> dettagli;
    // flag/info documenti associati
    private Boolean hasModello04;
    private Boolean hasSchedaVaccinazione;
    private String stato;
}
