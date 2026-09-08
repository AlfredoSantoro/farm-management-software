package com.agricolacertini.persistence.repository;

import com.agricolacertini.application.model.domain.StatoOrdine;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.repository.projection.OrdineReportSummaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface OrdineRepository extends JpaRepository<Ordine, Long>, JpaSpecificationExecutor<Ordine> {

    @Query("""
            SELECT COUNT(o) AS numeroOrdini,
                   COALESCE(SUM(o.spesaMangime), 0) AS totaleSpesaMangime,
                   COALESCE(SUM(o.spesaScatole), 0) AS totaleSpesaScatole
            FROM Ordine o
            WHERE o.stato = :stato AND o.data BETWEEN :dataInizio AND :dataFine
            """)
    OrdineReportSummaryProjection getReportSummary(@Param("stato") StatoOrdine stato,
                                                   @Param("dataInizio") LocalDate dataInizio,
                                                   @Param("dataFine") LocalDate dataFine);
}

