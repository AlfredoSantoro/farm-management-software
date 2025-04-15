package com.agricolacertini.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Entity
@Table(name = "CLIENTE")
@Getter
@Setter
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(name = "NOME")
    private String name;
    @Column(name = "COGNOME")
    private String surname;
    @Column(name = "CELLULARE")
    private String phone;
    @Column(name = "CF", unique = true)
    private String fiscalCode;
    @Column(name = "INDIRIZZO")
    private String address;
    @Column(name = "PROV")
    private String province;
    @Column(name = "COMUNE")
    private String municipality;
    @Column(name = "ELIMINATO", nullable = false)
    private Boolean deleted = false;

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
