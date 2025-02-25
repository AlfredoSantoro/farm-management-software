package com.agricolacertini.mapper;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    ClientEntity clientDtoToClient(CreateClientDto createClientDto);
    ClientEntity updateClient(@MappingTarget ClientEntity clientEntityToBeUpdated, UpdateClientDto createClientDto);
    ViewClientDto clientToViewClientDto(ClientEntity clientEntity);
}
