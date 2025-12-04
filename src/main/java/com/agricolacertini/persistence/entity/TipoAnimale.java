package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "TIPO_ANIMALE", schema = "certini")
@Getter
@Setter
public class TipoAnimale {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String razza;
    private String colore;
    private String note;
}
