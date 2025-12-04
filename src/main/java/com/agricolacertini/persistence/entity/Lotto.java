package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Lotto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Surrogate key per semplicità

    @Column(name = "data_di_nascita", nullable = false)
    private LocalDate dataDiNascita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_animale", nullable = false)
    private TipoAnimale tipoAnimale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_locale", nullable = false)
    private Locale locale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fornitore", nullable = false)
    private Fornitore fornitore;

    @Column(name = "quantita_iniziale", nullable = false)
    private Integer quannitaIniziale;

    @Column(name = "quantita_corrente", nullable = false)
    private Integer quantitaCorrente;

    @Column(name = "prezzo_unitario")
    private BigDecimal prezzoUnitario;

    @Column(name = "numero_morti")
    private Integer numeroMorti = 0;
}
