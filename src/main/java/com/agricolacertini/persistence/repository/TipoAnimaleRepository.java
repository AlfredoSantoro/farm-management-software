package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.TipoAnimale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoAnimaleRepository extends JpaRepository<TipoAnimale, Long> { }
