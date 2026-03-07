package com.agricolacertini.business.mapper;


import com.agricolacertini.application.model.api.lotti.LottoDTODashboard;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserInput;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserUpdate;
import com.agricolacertini.application.model.api.lotti.LottoDtoMapperInput;
import com.agricolacertini.persistence.entity.Lotto;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface LottoMapper {

    @Mapping(source = "locale.id", target = "localeId")
    @Mapping(source = "locale.nome", target = "locale")
    @Mapping(source = "fornitore.id", target = "fornitoreId")
    @Mapping(source = "fornitore.codiceProvenienza", target = "codiceProvenienza")
    @Mapping(source = "animale.id", target = "animaleId")
    @Mapping(source = "animale.razza", target = "razza")
    @Mapping(source = "animale.colore", target = "colore")
    LottoDTODashboard toDTO(Lotto entity);

    Lotto toEntity(LottoDtoMapperInput dto);
    LottoDTOUserInput toUserInput(LottoDTOUserUpdate lottoDTOUpdate);
}
