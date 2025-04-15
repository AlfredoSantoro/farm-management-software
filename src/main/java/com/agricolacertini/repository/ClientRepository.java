package com.agricolacertini.repository;

import com.agricolacertini.entity.ClientiEntity;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository // it's not necessary, but it is considered a good practice to use.
public interface ClientRepository extends PagingAndSortingRepository<ClientiEntity, Long>, ListCrudRepository<ClientiEntity, Long> {}
