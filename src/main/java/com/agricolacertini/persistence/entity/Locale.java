package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "LOCALE")
@Data
public class Locale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;
}
