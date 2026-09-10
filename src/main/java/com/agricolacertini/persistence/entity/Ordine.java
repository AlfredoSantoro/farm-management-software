package com.agricolacertini.persistence.entity;

import com.agricolacertini.application.model.domain.OrdineType;
import com.agricolacertini.application.model.domain.StatoOrdine;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "ORDINE",  schema = "certini")
@Data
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

    @OneToMany(mappedBy = "ordine", cascade = ALL, orphanRemoval = true)
    private List<DettaglioOrdine> dettagli = new ArrayList<>();

    @Column(name = "STATO", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private StatoOrdine stato;

    @Column(name = "TIPO_ORDINE", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private OrdineType orderType;

    @Column(name = "NOTE_ORDINE")
    private String noteOrdine;

    @Column(name = "NOTE_SCATOLE")
    private String noteScatole;

    @Column(name = "NOTE_MANGIME")
    private String noteMangime;

    @Column(name = "SPESA_SCATOLE")
    private BigDecimal spesaScatole;

    @Column(name = "SPESA_MANGIME")
    private BigDecimal spesaMangime;

    @Column(name = "SCONTO")
    private BigDecimal sconto;

    @Column(name = "TOTALE", nullable = false)
    private Double totale;

    public void addDettaglio(DettaglioOrdine det) {
        dettagli.add(det);
        det.setOrdine(this);
    }

    public void removeDettaglio(DettaglioOrdine det) {
        if (dettagli.remove(det)) {
            det.setOrdine(null);
        }
    }

    public void removeDettagliAndUpdateLottoQnt() {
        this.dettagli.forEach(dettaglioOrdine -> {
            final var lotto = dettaglioOrdine.getLotto();
            lotto.setQuantitaCorrente(lotto.getQuantitaCorrente() + dettaglioOrdine.getQuantita());
            dettaglioOrdine.setOrdine(null);
        });
        this.dettagli.clear();
    }
}

