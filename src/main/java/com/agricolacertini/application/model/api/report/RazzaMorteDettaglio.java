package com.agricolacertini.application.model.api.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RazzaMorteDettaglio {
    private Integer numeroMorti;
    private String locale;
}