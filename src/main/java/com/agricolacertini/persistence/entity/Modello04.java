package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "MODELLO04", schema = "certini")
@Data
@NoArgsConstructor
public class Modello04 {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_MODELLO")
    private Long id;

    @Column(name = "NOME_FILE", nullable = false, unique = true)
    private String nomeFile;

    // TODO: verifica campo serie e progressivo
    @Column(name = "SERIE")
    private String serie;

    @Column(name = "PROGRESSIVO",
            insertable = false,
            updatable = false)
    private Long progressivo;

    @Column(name = "BLOB_NAME", nullable = false, unique = true)
    private String blobName;

    @OneToOne(optional = false)
    @JoinColumn(name = "ORDINE_ID", nullable = false, unique = true)
    private Ordine ordine;
}

