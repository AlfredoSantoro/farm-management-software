package com.agricolacertini.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "FORNITORE", schema = "certini")
@Getter
@Setter
public class SupplierEntity {

    @Id
    @Column(name = "CODICE_PROVENIENZA")
    private String codiceProvenienza;
    @Column(name = "PARTITA_IVA", nullable = false, unique = true)
    private String partitaIva;
    private String telefono;
    private String indirizzo;

    public SupplierEntity() {}

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SupplierEntity that = (SupplierEntity) o;
        return Objects.equals(codiceProvenienza, that.codiceProvenienza);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(codiceProvenienza);
    }
}
