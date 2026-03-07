package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "DETTAGLIO_ORDINE", schema = "certini")
@Getter
@Setter
@NoArgsConstructor
public class DettaglioOrdine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DETTAGLIO_ORDINE")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ORDINE", nullable = false)
    private Ordine ordine;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_LOTTO", nullable = false)
    private Lotto lotto;

    @Column(name = "QUANTITA", nullable = false)
    private Integer quantita;

    @Column(name = "PESO", precision = 10, scale = 3)
    private BigDecimal peso;

    @Column(name = "PREZZO_UNITARIO", precision = 10, scale = 2)
    private BigDecimal prezzoUnitario;

    @Column(name = "NOTE")
    private String note;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DettaglioOrdine that = (DettaglioOrdine) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

