package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "MODELLO4_RIGA", schema = "certini")
@Data
@NoArgsConstructor
public class Modello4Riga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MODELLO4_RIGA")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MODELLO4", nullable = false)
    private Modello04 modello4;

    @Column(name = "SPECIE")
    private String specie;

    @Column(name = "CONTENITORI")
    private String contenitori;

    @Column(name = "CODICI_DI_PROVENIENZA")
    private String codiciDiProvenienza;

    @Column(name = "QUANTITA")
    private Integer quantita;

    // riferimento (non gestito da JPA come relazione) al DettaglioOrdine da cui la riga e' stata generata:
    // serve solo a correlare le richieste di aggiornamento del modello04 con la riga corretta, il modello04
    // resta indipendente dal DettaglioOrdine
    @Column(name = "ID_DETTAGLIO_ORDINE")
    private Long idDettaglioOrdine;
}
