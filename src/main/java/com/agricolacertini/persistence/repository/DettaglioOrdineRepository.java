package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.DettaglioOrdine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DettaglioOrdineRepository extends JpaRepository<DettaglioOrdine, Long> {
    List<DettaglioOrdine> findByOrdineId(Long ordineId);
}

