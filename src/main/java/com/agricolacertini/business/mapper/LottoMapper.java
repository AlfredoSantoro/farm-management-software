package com.agricolacertini.business.mapper;


import com.agricolacertini.application.model.dto.LottoDTO;
import com.agricolacertini.persistence.entity.Lotto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LottoMapper {

    @Mapping(source = "locale.id", target = "localeId")
    @Mapping(source = "locale.nome", target = "locale")
    @Mapping(source = "fornitore.id", target = "fornitoreId")
    @Mapping(source = "fornitore.codiceProvenienza", target = "codiceProvenienza")
    @Mapping(source = "tipoAnimale.id", target = "tipoAnimaleId")
    @Mapping(source = "tipoAnimale.razza", target = "razza")
    LottoDTO toDTO(Lotto entity);

    @Mapping(source = "localeId", target = "locale.id")
    @Mapping(source = "fornitoreId", target = "fornitore.id")
    @Mapping(source = "tipoAnimaleId", target = "tipoAnimale.id")
    Lotto toEntity(LottoDTO dto);
}
