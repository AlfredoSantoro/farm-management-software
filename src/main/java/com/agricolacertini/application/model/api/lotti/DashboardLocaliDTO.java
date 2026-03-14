package com.agricolacertini.application.model.api.lotti;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DashboardLocaliDTO {
    private Integer animaliTotali;
    private Integer animaliViviTotali;
    private Integer animaliMortiTotali;
    private List<DettaglioLocale> dettagliLocali;

    public DashboardLocaliDTO() {
        	this.animaliTotali = 0;
        	this.animaliViviTotali = 0;
        	this.animaliMortiTotali = 0;
        	this.dettagliLocali = List.of();
    }
}
