package com.agricolacertini.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Entity
@Getter
@Setter
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    private String surname;
    private String address;
    private String province;
    @Column(name = "FISCAL_CODE", unique = true)
    private String fiscalCode;
    @Column(name = "IS_DELETED")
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
