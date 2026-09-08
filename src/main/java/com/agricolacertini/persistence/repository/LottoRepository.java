package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.repository.projection.RazzaMorteProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LottoRepository extends JpaRepository<Lotto, Long> {

    @Query("SELECT lotto FROM Lotto lotto JOIN FETCH lotto.locale JOIN FETCH lotto.fornitore JOIN FETCH lotto.animale where lotto.quantitaCorrente > 0")
    List<Lotto> findAllWithAssociations();

    List<Lotto> findByLocaleIdAndQuantitaCorrenteGreaterThan(Long localeId, Integer quantitaCorrente);

    @Query("""
            SELECT a.razza AS razza,
                   l.locale.nome AS localeNome,
                   SUM(l.numeroMorti) AS numeroMorti
            FROM Lotto l
            JOIN l.animale a
            WHERE l.dataMorte IS NOT NULL AND l.dataMorte BETWEEN :dataInizio AND :dataFine AND l.numeroMorti > 0
            GROUP BY a.razza, l.locale.nome
            """)
    List<RazzaMorteProjection> sumMortiByRazza(@Param("dataInizio") LocalDate dataInizio,
                                               @Param("dataFine") LocalDate dataFine);
}
