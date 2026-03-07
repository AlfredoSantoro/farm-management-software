package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.VenditaType;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DettaglioOrdineRequest {
    private Long id;          // per update riga
    private Long idLotto;
    private Integer quantita;
    private Double peso;
    private Double prezzoUnitario;
    private String note;
    private VenditaType venditaType;
}
