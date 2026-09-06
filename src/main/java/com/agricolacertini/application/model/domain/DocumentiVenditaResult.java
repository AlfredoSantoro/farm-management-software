package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentiVenditaResult {
    private byte[] modello04;
    private byte[] schedaVaccinazione;
}