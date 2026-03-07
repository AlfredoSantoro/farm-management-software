package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchedaVaccinazioneRepository extends JpaRepository<SchedaVaccinazione, Long> {
    Optional<SchedaVaccinazione> findByOrdineId(Long ordineId);
}

