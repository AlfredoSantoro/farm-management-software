package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.StatoOrdine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdineUpdateRequest {
    @NotNull
    private LocalDate data;
    @NotNull
    private Long idCliente;
    @NotNull
    private StatoOrdine stato;
    private String noteOrdine;
    private String noteScatole;
    private String noteMangime;
    private BigDecimal spesaScatole;
    private BigDecimal spesaMangime;
    @PositiveOrZero
    private BigDecimal sconto;
    @NotEmpty
    @Valid
    private List<DettaglioOrdineRequest> dettagli;
}
