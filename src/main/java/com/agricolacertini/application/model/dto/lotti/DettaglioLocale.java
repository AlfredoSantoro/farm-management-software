package com.agricolacertini.application.model.dto.lotti;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DettaglioLocale {
    private Long localeId;
    private String locale;
    private Integer totaleAnimaliCorrenti;
    private Integer quantitaIniziale;
    private List<LottoDTODashboard> lotti; // La lista degli animali in questo locale
}
