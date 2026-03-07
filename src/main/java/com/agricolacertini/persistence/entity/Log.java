package com.agricolacertini.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "LOG", schema = "certini")
@Data
public class Log {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_evento", nullable = false)
    private LocalDateTime dataEvento;

    @Column(name = "utente", nullable = false)
    private String utente;

    @Column(name = "tipo_operazione", nullable = false)
    private String tipoOperazione;

    @Column(name = "valore_corrente", nullable = false)
    private String valoreCorrente;

    @Column(name = "valore_precedente", nullable = false)
    private String valorePrecedente;

    @Column(name = "descrizione")
    private String descrizione;

    @Column(name = "tabella_target", nullable = false)
    private String tabellaTarget;

    @Column(name = "id_record_target", nullable = false)
    private String idRecordTarget;
}
