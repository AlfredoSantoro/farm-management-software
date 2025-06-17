package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.dto.client.CreateDtoCliente;
import com.agricolacertini.application.model.dto.client.UpdateDtoCliente;
import com.agricolacertini.application.model.dto.client.RicercaClientiDto;
import com.agricolacertini.persistence.entity.ClienteEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ClienteMapper {

    ClienteEntity clientDtoToClient(CreateDtoCliente createClientDto);
    ClienteEntity updateClient(@MappingTarget ClienteEntity clienteEntityToBeUpdated, UpdateDtoCliente createClientDto);
    RicercaClientiDto clientToRicercaClientiDto(ClienteEntity clienteEntity);
}
