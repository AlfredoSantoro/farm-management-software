package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ANIMALE", schema = "certini")
@NoArgsConstructor
@Data
public class Animale {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String razza;
    private String colore;
    private String note;

    public Animale(String razza, String colore, String note) {
        this.razza = razza;
        this.colore = colore;
        this.note = note;
    }
}
