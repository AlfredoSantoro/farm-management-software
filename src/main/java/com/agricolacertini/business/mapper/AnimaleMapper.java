package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.animali.AnimaleDropdownDTO;
import com.agricolacertini.persistence.entity.Animale;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface AnimaleMapper {
    AnimaleDropdownDTO animaleToAnimaleDropdownDTO(Animale animaleEntity);
}
