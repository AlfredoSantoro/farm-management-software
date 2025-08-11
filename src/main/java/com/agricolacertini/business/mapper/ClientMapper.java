package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.dto.client.CreateDtoClient;
import com.agricolacertini.application.model.dto.client.UpdateDtoClient;
import com.agricolacertini.application.model.dto.client.SearchClientsDto;
import com.agricolacertini.persistence.entity.ClientEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    ClientEntity clientDtoToClientEntity(CreateDtoClient createClientDto);
    ClientEntity updateClient(@MappingTarget ClientEntity clientEntityToBeUpdated, UpdateDtoClient createClientDto);
    SearchClientsDto clientToSearchClientsDto(ClientEntity clientEntity);
}
