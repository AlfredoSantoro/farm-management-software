package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.dto.client.CreateDtoClient;
import com.agricolacertini.application.model.dto.client.SearchClientsDto;
import com.agricolacertini.application.model.dto.client.UpdateDtoClient;
import com.agricolacertini.persistence.entity.ClientEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * Mapper interface for converting between various client-related DTOs and the {@code ClientEntity} domain model.
 * This interface leverages MapStruct to map data between layers in a Spring-based application.
 *
 * It supports mapping for creating and updating clients, as well as converting {@code ClientEntity}
 * to client search result DTOs.
 *
 * The mapping strategy is constructor-based injection, ensuring proper dependency injection
 * in a Spring application context.
 */
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    /**
     * Maps a {@link CreateDtoClient} data transfer object to a {@link ClientEntity} domain entity.
     * This method facilitates the conversion of client-related data from the DTO layer
     * to the entity layer for persistence or other operations.
     *
     * @param createClientDto the {@code CreateDtoClient} object containing client information
     *                        that needs to be mapped to a {@code ClientEntity}.
     * @return a {@code ClientEntity} object representing the mapped client information
     *         from the provided {@code CreateDtoClient}.
     */
    ClientEntity clientDtoToClientEntity(CreateDtoClient createClientDto);
    /**
     * Updates the fields of an existing {@code ClientEntity} using data from the provided
     * {@code UpdateDtoClient}. This method is designed for partial or full updates
     * of the given {@code ClientEntity}. The source DTO's properties will overwrite
     * the corresponding fields in the target entity, preserving existing data for
     * fields not specified in the DTO.
     *
     * @param clientEntityToBeUpdated the target {@code ClientEntity} to update
     * @param createClientDto the {@code UpdateDtoClient} containing the updated data
     * @return the updated {@code ClientEntity} after the mapping process
     */
    ClientEntity updateClient(@MappingTarget ClientEntity clientEntityToBeUpdated, UpdateDtoClient createClientDto);
    /**
     * Converts a {@code ClientEntity} to a {@code SearchClientsDto}.
     * This method maps the relevant fields from a {@code ClientEntity} object
     * to create a {@code SearchClientsDto} representation for client search results.
     *
     * @param clientEntity the {@code ClientEntity} to be converted
     *                     containing the client information from the database
     * @return a {@code SearchClientsDto} containing the mapped client data
     *         including id, nome, cognome, and indirizzo
     */
    SearchClientsDto clientToSearchClientsDto(ClientEntity clientEntity);
}
