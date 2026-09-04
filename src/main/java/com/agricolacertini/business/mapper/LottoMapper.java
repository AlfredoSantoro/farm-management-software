package com.agricolacertini.business.mapper;


import com.agricolacertini.application.model.api.lotti.*;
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

    @Mapping(source = "id", target = "idLotto")
    @Mapping(source = "animale.id", target = "idAnimale")
    @Mapping(source = "animale.razza", target = "razza")
    @Mapping(source = "animale.colore", target = "colore")
    @Mapping(source = "fornitore.codiceProvenienza", target = "codiceProvenienza")
    @Mapping(source = "fornitore.id", target = "fornitoreId")
    @Mapping(source = "quantitaCorrente", target = "quantita")
    LottiLocaleDTO toLottiLocaleDTO(Lotto entity);

    Lotto toEntity(LottoDtoMapperInput dto);
    LottoDTOUserInput toUserInput(LottoDTOUserUpdate lottoDTOUpdate);
}
