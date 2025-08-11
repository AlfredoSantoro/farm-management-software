package com.agricolacertini.persistence.repository;

import com.agricolacertini.persistence.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // it's not necessary, but it is considered a good practice to use.
public interface ClientRepository extends JpaRepository<ClientEntity, Long>, JpaSpecificationExecutor<ClientEntity> {

    /**
     * Retrieves a client entity by its unique identifier, where the client is not marked as deleted.
     *
     * @param id the unique identifier of the client to retrieve
     * @return an {@code Optional} containing the {@code ClientEntity} if found and not marked as deleted,
     *         otherwise an empty {@code Optional}
     */
    Optional<ClientEntity> findByIdAndEliminatoFalse(Long id);

}
