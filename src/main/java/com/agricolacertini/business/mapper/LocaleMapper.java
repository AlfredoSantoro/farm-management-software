package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.locali.LocaleDropdownDTO;
import com.agricolacertini.persistence.entity.Locale;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface LocaleMapper {
    LocaleDropdownDTO localeToLocaleDropdownDTO(Locale localeEntity);
}
