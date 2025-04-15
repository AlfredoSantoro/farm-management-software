package com.agricolacertini.mapper;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientiEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    ClientiEntity clientDtoToClient(CreateClientDto createClientDto);
    ClientiEntity updateClient(@MappingTarget ClientiEntity clientiEntityToBeUpdated, UpdateClientDto createClientDto);
    ViewClientDto clientToViewClientDto(ClientiEntity clientiEntity);
}
