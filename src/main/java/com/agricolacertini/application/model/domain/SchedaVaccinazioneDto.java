package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SchedaVaccinazioneDto {
    private String clienteNomeCompleto;
    private String clienteIndirizzo;
    private String clienteComune;
    private String clienteProvincia;
    private String clienteTelefono;
    private String dataAcquisto;
    private List<SchedaVaccinazioneDettagliDto> dettagli;
    private BigDecimal totaleSpesaAnimali;
    private List<Mangime> mangimi;
    private List<Scatole> scatole;
    private BigDecimal totaleOrdine;
    private BigDecimal sconto;
    private Long numeroDocumento;
}
