package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {
    private byte[] modello4Pdf;
    private byte[] schedaVaccinazionePdf;
    private String nomeFile;
}
