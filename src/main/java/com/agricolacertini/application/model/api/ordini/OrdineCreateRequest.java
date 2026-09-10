package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.OrdineType;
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
public class OrdineCreateRequest {
    @NotNull
    private LocalDate data;
    @NotNull
    private Long idCliente;
    private String noteOrdine;
    private String noteScatole;
    private String noteMangime;
    @NotNull
    private StatoOrdine stato;
    @NotNull
    private OrdineType orderType;
    private BigDecimal spesaScatole;
    private BigDecimal spesaMangime;
    @PositiveOrZero
    private BigDecimal sconto;
    @NotEmpty
    @Valid
    private List<DettaglioOrdineRequest> dettagli;
}
