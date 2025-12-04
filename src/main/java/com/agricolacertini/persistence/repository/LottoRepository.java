package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Lotto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LottoRepository extends JpaRepository<Lotto, Long> {

    @Query("SELECT a FROM Lotto a JOIN FETCH a.locale JOIN FETCH a.fornitore JOIN FETCH a.tipoAnimale")
    List<Lotto> findAllWithAssociations();
}
