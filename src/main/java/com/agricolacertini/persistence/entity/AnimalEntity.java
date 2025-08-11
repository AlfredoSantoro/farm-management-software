package com.agricolacertini.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ANIMALE", schema = "certini")
@Getter
@Setter
public class AnimalEntity {
    @Id
    @Column(name = "NOME_RAZZA")
    private String nomeRazza;
    private String colore;
    private String note;
}
