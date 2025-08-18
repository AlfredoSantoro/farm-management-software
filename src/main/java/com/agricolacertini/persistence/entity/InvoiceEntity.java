package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "FATTURA", schema = "certini")
@Getter
@Setter
public class InvoiceEntity {

    @EmbeddedId
    private InvoiceId id;

    @ManyToOne
    @MapsId("idRazza")
    @JoinColumn(name = "id_animal")
    private AnimalEntity animal;

    @ManyToOne
    @MapsId("idSupplier")
    @JoinColumn(name = "id_supplier")
    private SupplierEntity supplierEntity;

    @Column(name = "QUANTITA_RICEVUTA")
    private Integer quantityReceived;

    @Column(name = "NOTE")
    private String note;

    @Column(name = "PAGATA")
    private boolean isPaid;
}
