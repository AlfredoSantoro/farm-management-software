package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ORDINE",  schema = "certini")
@Getter
@Setter
@NoArgsConstructor
public class Ordine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ORDINE")
    private Long id;

    @Column(name = "DATA", nullable = false)
    private LocalDate data;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CLIENTE", nullable = false)
    private Cliente cliente;

    @Column(name = "STATO", nullable = false, length = 30)
    private String stato;

    @Column(name = "NOTE_ORDINE")
    private String noteOrdine;

    @Column(name = "NOTE_SCATOLE")
    private String noteScatole;

    @Column(name = "NOTE_MANGIME")
    private String noteMangime;

    @Column(name = "SPESA_SCATOLE", precision = 10, scale = 2)
    private BigDecimal spesaScatole;

    @Column(name = "SPESA_MANGIME", precision = 10, scale = 2)
    private BigDecimal spesaMangime;

    @Column(name = "TOTALE", precision = 10, scale = 2, nullable = false)
    private BigDecimal totale;
}

