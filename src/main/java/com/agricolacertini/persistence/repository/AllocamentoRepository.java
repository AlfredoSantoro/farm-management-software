package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Allocamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AllocamentoRepository extends JpaRepository<Allocamento, Long> {}
