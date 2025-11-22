package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Fornitore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FornitoreRepository extends JpaRepository<Fornitore, Long> { }
