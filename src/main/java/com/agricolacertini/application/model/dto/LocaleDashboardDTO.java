package com.agricolacertini.application.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocaleDashboardDTO {
    private Long localeId;
    private String locale;
    private Integer totaleAnimali; // Somma calcolata dal BE
    private List<LottoDTO> lotti; // La lista degli animali in questo locale
}
