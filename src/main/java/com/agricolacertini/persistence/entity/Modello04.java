package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import static org.hibernate.generator.EventType.INSERT;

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

    @Column(name = "SERIE")
    private String serie;

    @ColumnDefault("NEXT VALUE FOR CERTINI.SEQ_MODELLO04_PROGRESSIVO")
    @Generated(event = {INSERT})
    @Column(name = "PROGRESSIVO", nullable = false, unique = true,
            insertable = false, updatable = false)
    private Long progressivo;

    @Column(name = "BLOB_NAME", nullable = false, unique = true)
    private String blobName;

    @OneToOne(optional = false)
    @JoinColumn(name = "ORDINE_ID", nullable = false, unique = true)
    private Ordine ordine;
}

