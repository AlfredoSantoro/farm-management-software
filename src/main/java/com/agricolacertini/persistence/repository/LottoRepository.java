package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Lotto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LottoRepository extends JpaRepository<Lotto, Long> {

    @Query("SELECT lotto FROM Lotto lotto JOIN FETCH lotto.locale JOIN FETCH lotto.fornitore JOIN FETCH lotto.animale where lotto.quantitaCorrente > 0")
    List<Lotto> findAllWithAssociations();

    List<Lotto> findByLocaleIdAndQuantitaCorrenteGreaterThan(Long localeId, Integer quantitaCorrente);
}
