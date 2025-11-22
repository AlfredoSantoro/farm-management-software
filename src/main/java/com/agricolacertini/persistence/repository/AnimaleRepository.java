package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Animale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnimaleRepository extends JpaRepository<Animale, Long> { }
