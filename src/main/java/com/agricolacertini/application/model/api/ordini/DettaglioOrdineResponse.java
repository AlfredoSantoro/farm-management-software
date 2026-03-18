package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.VenditaType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DettaglioOrdineResponse {
    private Long id;
    private Long idLotto;
    private Long idLocale;
    private String nomeLocale;
    private Long idAnimale;
    private Long idFornitore;
    private LocalDate dataDiNascita;
    private String codiceProvenienza;
    private String descrizioneAnimale; // razza
    private Integer quantita;
    private BigDecimal peso;
    private BigDecimal prezzoUnitario;
    private String note;
    private VenditaType venditaType;
}