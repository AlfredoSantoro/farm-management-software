package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SCHEDA_VACCINAZIONE", schema = "certini")
@Data
@NoArgsConstructor
public class SchedaVaccinazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SCHEDA_VACCINAZIONE")
    private Long id;

    @Column(name = "NOME_FILE", nullable = false, unique = true)
    private String nomeFile;

    @Column(name = "BLOB_URL", nullable = false, unique = true)
    private String blobUrl;

    @OneToOne(optional = false)
    @JoinColumn(name = "ORDINE_ID", nullable = false, unique = true)
    private Ordine ordine;
}

