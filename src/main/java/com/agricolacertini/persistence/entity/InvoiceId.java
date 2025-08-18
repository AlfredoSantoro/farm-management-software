package com.agricolacertini.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceId implements Serializable {

    private Long idRazza;
    private Long idSupplier;
    @Column(name = "data_timestamp")
    private LocalDateTime dateTimestamp;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceId invoiceId = (InvoiceId) o;
        return Objects.equals(idRazza, invoiceId.idRazza) && Objects.equals(idSupplier, invoiceId.idSupplier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRazza, idSupplier);
    }
}
