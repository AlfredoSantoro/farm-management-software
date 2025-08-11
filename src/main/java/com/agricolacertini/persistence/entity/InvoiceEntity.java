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
    @MapsId("nomeRazza")
    @JoinColumn(name = "NOME_RAZZA")
    private AnimalEntity animal;

    @ManyToOne
    @MapsId("codiceProvenienza")
    @JoinColumn(name = "CODICE_PROVENIENZA")
    private SupplierEntity supplierEntity;

    @Column(name = "QUANTITA_RICEVUTA")
    private Integer quantityReceived;

    private String note;
    private boolean isPaid;
}
