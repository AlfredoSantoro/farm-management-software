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

    private String nomeRazza;
    private String codiceProvenienza;
    @Column(name = "data_timestamp")
    private LocalDateTime dateTimestamp;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceId invoiceId = (InvoiceId) o;
        return Objects.equals(nomeRazza, invoiceId.nomeRazza) && Objects.equals(codiceProvenienza, invoiceId.codiceProvenienza) && Objects.equals(dateTimestamp, invoiceId.dateTimestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nomeRazza, codiceProvenienza, dateTimestamp);
    }
}
