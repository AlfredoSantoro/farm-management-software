package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.Fattura;
import com.agricolacertini.persistence.entity.InvoiceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FatturaRepository extends JpaRepository<Fattura, InvoiceId> { }
