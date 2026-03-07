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
public class OrdineCreateRequest {
    private LocalDate data;
    private Long idCliente;
    private String noteOrdine;
    private String noteScatole;
    private String noteMangime;
    private BigDecimal spesaScatole;
    private BigDecimal spesaMangime;
    private List<DettaglioOrdineRequest> dettagli;
}
