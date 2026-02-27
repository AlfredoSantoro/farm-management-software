package com.agricolacertini.application.model.dto.lotti;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardLocaliDto {
    private Integer animaliTotali;
    private Integer animaliViviTotali;
    private Integer animaliMortiTotali;
    private List<DettaglioLocale> dettagliLocali;
}
