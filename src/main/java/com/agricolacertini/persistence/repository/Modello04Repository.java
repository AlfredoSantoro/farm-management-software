package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Modello04;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface Modello04Repository extends JpaRepository<Modello04, Long> {
    Optional<Modello04> findByOrdineId(Long ordineId);
}
