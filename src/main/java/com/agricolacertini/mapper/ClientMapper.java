package com.agricolacertini.mapper;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.Client;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    Client clientDtoToClient(CreateClientDto createClientDto);
    Client updateClient(@MappingTarget Client clientToBeUpdated, UpdateClientDto createClientDto);
    ViewClientDto clientToViewClientDto(Client client);
}
