package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "CLIENTE", schema = "certini")
@Getter
@Setter
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(name = "NOME", nullable = false)
    private String nome;
    @Column(name = "COGNOME", nullable = false)
    private String cognome;
    @Column(name = "CELLULARE", nullable = false)
    private String cellulare;
    @Column(name = "CODICE_FISCALE", unique = true)
    private String codiceFiscale;
    @Column(name = "INDIRIZZO", nullable = false)
    private String indirizzo;
    @Column(name = "PROV", nullable = false)
    private String provincia;
    @Column(name = "COMUNE", nullable = false)
    private String comune;
    @Column(name = "CODICE_IDENTIFICATIVO_ASL")
    private String codiceIdentificativoAsl;
    @Column(name = "DATA_DI_NASCITA")
    private LocalDate dataNascita;
    @Column(name = "ELIMINATO", nullable = false)
    private Boolean eliminato = false;

    public ClientEntity() {}

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClientEntity clientEntity = (ClientEntity) o;
        return Objects.equals(id, clientEntity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
