package com.agricolacertini.persistence.repository;

import com.agricolacertini.application.model.domain.StatoOrdine;
import com.agricolacertini.persistence.entity.DettaglioOrdine;
import com.agricolacertini.persistence.repository.projection.RazzaVenditaProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DettaglioOrdineRepository extends JpaRepository<DettaglioOrdine, Long> {
    List<DettaglioOrdine> findByOrdineId(Long ordineId);

    @Query("""
            SELECT a.razza AS razza,
                   SUM(d.quantita) AS quantita,
                   SUM(CASE WHEN d.peso IS NOT NULL THEN d.peso * d.prezzoUnitario ELSE d.quantita * d.prezzoUnitario END) AS totale
            FROM DettaglioOrdine d
            JOIN d.ordine o
            JOIN d.lotto l
            JOIN l.animale a
            WHERE o.stato = :stato AND o.data BETWEEN :dataInizio AND :dataFine
            GROUP BY a.razza
            """)
    List<RazzaVenditaProjection> sumVenditeByRazza(@Param("stato") StatoOrdine stato,
                                                   @Param("dataInizio") LocalDate dataInizio,
                                                   @Param("dataFine") LocalDate dataFine);
}

