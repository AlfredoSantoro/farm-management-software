package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "FATTURA", schema = "certini")
@Data
public class Fattura {

    @EmbeddedId
    private InvoiceId id;

    @ManyToOne
    @MapsId("idRazza")
    @JoinColumn(name = "id_animal")
    private Animale animal;

    @ManyToOne
    @MapsId("idSupplier")
    @JoinColumn(name = "id_supplier")
    private Fornitore fornitore;

    @Column(name = "QUANTITA_RICEVUTA")
    private Integer quantityReceived;

    @Column(name = "NOTE")
    private String note;

    @Column(name = "PAGATA")
    private boolean isPaid;
}
