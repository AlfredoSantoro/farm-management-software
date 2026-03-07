package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MODELLO04", schema = "certini")
@Data
@NoArgsConstructor
public class Modello04 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MODELLO")
    private Long id;

    @Column(name = "NOME_FILE", nullable = false, unique = true)
    private String nomeFile;

    @Column(name = "SERIE", unique = true, nullable = false)
    private String serie;

    @Column(name = "PROGRESSIVO", unique = true, nullable = false)
    private String progressivo;

    @Column(name = "BLOB_URL", nullable = false, unique = true)
    private String blobUrl; // aggiunta per URL Blob

    @OneToOne(optional = false)
    @JoinColumn(name = "ORDINE_ID", nullable = false, unique = true)
    private Ordine ordine;
}

