package com.agricolacertini.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Entity
@Table(name = "CLIENTE")
@Getter
@Setter
public class ClientiEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(name = "NOME")
    private String nome;
    @Column(name = "COGNOME")
    private String cognome;
    @Column(name = "CELLULARE")
    private String cellulare;
    @Column(name = "CF", unique = true)
    private String codiceFiscale;
    @Column(name = "INDIRIZZO")
    private String indirizzo;
    @Column(name = "PROV")
    private String provincia;
    @Column(name = "COMUNE")
    private String comune;
    @Column(name = "ELIMINATO", nullable = false)
    private Boolean eliminato = false;

    public ClientiEntity() {}

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClientiEntity clientiEntity = (ClientiEntity) o;
        return Objects.equals(id, clientiEntity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
