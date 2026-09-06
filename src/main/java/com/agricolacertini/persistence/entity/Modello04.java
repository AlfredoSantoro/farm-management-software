package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "MODELLO04", schema = "certini")
@Data
@NoArgsConstructor
public class Modello04 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PROGRESSIVO")
    private Long progressivo;

    // valorizzato solo al momento della generazione del PDF, non alla creazione del modello04
    @Column(name = "NOME_FILE", unique = true)
    private String nomeFile;

    @Column(name = "SERIE")
    private String serie;

    // valorizzato solo al momento della generazione del PDF, non alla creazione del modello04
    @Column(name = "BLOB_NAME", unique = true)
    private String blobName;

    @OneToOne(optional = false)
    @JoinColumn(name = "ORDINE_ID", nullable = false, unique = true)
    private Ordine ordine;

    @Column(name = "DATA_DOCUMENTO")
    private LocalDate dataDocumento;

    @Column(name = "CLIENTE_NOME")
    private String clienteNome;

    @Column(name = "CLIENTE_COGNOME")
    private String clienteCognome;

    @Column(name = "CLIENTE_INDIRIZZO")
    private String clienteIndirizzo;

    @Column(name = "CLIENTE_COMUNE")
    private String clienteComune;

    @Column(name = "CLIENTE_PROVINCIA")
    private String clienteProvincia;

    @OneToMany(mappedBy = "modello4", cascade = ALL, orphanRemoval = true)
    private List<Modello4Riga> righe = new ArrayList<>();

    public void addRiga(Modello4Riga riga) {
        righe.add(riga);
        riga.setModello4(this);
    }
}
