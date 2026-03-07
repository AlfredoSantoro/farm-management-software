package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.api.ordini.validation.PesoOrQuantitaRequired;
import com.agricolacertini.application.model.domain.VenditaType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@PesoOrQuantitaRequired
public class DettaglioOrdineRequest {
    private Long id;          // per update riga
    @NotNull
    private Long idLotto;
    @Positive // opzionale ma se presente deve essere positivo
    private Integer quantita;
    @Positive // opzionale ma se presente deve essere positivo
    private Double peso;
    @NotNull
    @Positive
    private Double prezzoUnitario;
    private String note;
    @NotNull
    private VenditaType venditaType;
}
