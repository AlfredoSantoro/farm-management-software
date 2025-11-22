package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "allocamento_animali")
@Data
public class Allocamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Surrogate key per semplicità

    @Column(name = "data_di_nascita", nullable = false)
    private LocalDate dataDiNascita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animale_id", nullable = false)
    private AnimalEntity animale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_locale", nullable = false)
    private Locale locale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fornitore", nullable = false)
    private SupplierEntity fornitore;

    @Column(name = "quantita_allocata", nullable = false)
    private Integer quantita;

    @Column(name = "prezzo_fisso")
    private BigDecimal prezzo;

    @Column(name = "numero_morti")
    private Integer numeroMorti = 0;

    @Column(name = "attivo")
    private Boolean attivo = true;
}
