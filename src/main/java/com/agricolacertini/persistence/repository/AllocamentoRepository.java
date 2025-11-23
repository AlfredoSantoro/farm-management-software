package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Allocamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AllocamentoRepository extends JpaRepository<Allocamento, Long> {

    @Query("SELECT a FROM Allocamento a JOIN FETCH a.locale JOIN FETCH a.fornitore JOIN FETCH a.animale")
    List<Allocamento> findAllWithAssociations();
}
