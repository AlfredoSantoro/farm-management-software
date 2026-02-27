package com.agricolacertini.business.mapper;


import com.agricolacertini.application.model.dto.lotti.LottoDTO;
import com.agricolacertini.persistence.entity.Lotto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LottoMapper {

    @Mapping(source = "locale.id", target = "localeId")
    @Mapping(source = "locale.nome", target = "locale")
    @Mapping(source = "fornitore.id", target = "fornitoreId")
    @Mapping(source = "fornitore.codiceProvenienza", target = "codiceProvenienza")
    @Mapping(source = "animale.id", target = "animaleId")
    @Mapping(source = "animale.razza", target = "razza")
    LottoDTO toDTO(Lotto entity);

    Lotto toEntity(LottoDTO dto);
}
