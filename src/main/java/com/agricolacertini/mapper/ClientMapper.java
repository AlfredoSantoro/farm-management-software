package com.agricolacertini.mapper;

import com.agricolacertini.dto.ClientDto;
import com.agricolacertini.entity.Client;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClientMapper {

    Client clientDtoToClient(ClientDto clientDto);
    Client updateClient(@MappingTarget Client clientToBeUpdated, ClientDto clientDto);
}
