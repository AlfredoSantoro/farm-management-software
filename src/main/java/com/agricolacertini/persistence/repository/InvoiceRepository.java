package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.InvoiceEntity;
import com.agricolacertini.persistence.entity.InvoiceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, InvoiceId> { }
