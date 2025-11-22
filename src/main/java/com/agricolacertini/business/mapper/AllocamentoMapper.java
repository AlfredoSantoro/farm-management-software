package com.agricolacertini.business.mapper;


import com.agricolacertini.application.model.dto.AllocamentoDTO;
import com.agricolacertini.persistence.entity.Allocamento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AllocamentoMapper {

    @Mapping(source = "locale.id", target = "localeId")
    @Mapping(source = "locale.nome", target = "nomeLocale")
    @Mapping(source = "fornitore.id", target = "fornitoreId")
    @Mapping(source = "fornitore.codiceProvenienza", target = "codiceProvenienza")
    @Mapping(source = "animale.id", target = "animaleId")
    @Mapping(source = "animale.razza", target = "nomeRazza")
    AllocamentoDTO toDTO(Allocamento entity);

    @Mapping(source = "localeId", target = "locale.id")
    @Mapping(source = "fornitoreId", target = "fornitore.id")
    @Mapping(source = "animaleId", target = "animale.id")
    Allocamento toEntity(AllocamentoDTO dto);
}
