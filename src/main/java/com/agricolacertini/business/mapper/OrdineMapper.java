package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.persistence.entity.DettaglioOrdine;
import com.agricolacertini.persistence.entity.Ordine;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface OrdineMapper {

    // create
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "dettagli", ignore = true)
    Ordine toEntity(OrdineCreateRequest dto);

    // update: aggiorno i campi base, non i dettagli
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "dettagli", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totale", ignore = true)
    void updateOrdineFromDto(OrdineUpdateRequest dto, @MappingTarget Ordine entity);

    @Mapping(target = "lotto", ignore = true)
    @Mapping(target = "ordine", ignore = true)
    DettaglioOrdine toDettaglioEntity(DettaglioOrdineRequest dto);


    @Mapping(target = "idLotto", source = "lotto.id")
    @Mapping(target = "idLocale", source = "lotto.locale.id")
    @Mapping(target = "nomeLocale", source = "lotto.locale.nome")
    @Mapping(target = "idAnimale", source = "lotto.animale.id")
    @Mapping(target = "idFornitore", source = "lotto.fornitore.id")
    @Mapping(target = "dataDiNascita", source = "lotto.dataDiNascita")
    @Mapping(target = "codiceProvenienza", source = "lotto.fornitore.codiceProvenienza")
    @Mapping(target = "descrizioneAnimale", source = "lotto.animale.razza")
    @Mapping(target = "venditaType", expression = "java(entity.getPeso() != null ? com.agricolacertini.application.model.domain.VenditaType.AL_KG : com.agricolacertini.application.model.domain.VenditaType.PER_UNITA)")
    DettaglioOrdineResponse toDettaglioResponse(DettaglioOrdine entity);

    List<DettaglioOrdineResponse> toDettaglioResponseList(List<DettaglioOrdine> entities);

    @Mapping(target = "dettagli", ignore = true)
    @Mapping(target = "idCliente", source = "cliente.id")
    @Mapping(target = "totaleScatole", source = "spesaScatole")
    @Mapping(target = "totaleMangime", source = "spesaMangime")
    @Mapping(target = "totaleOrdine", source = "totale")
    OrdineResponse toOrdineResponse(Ordine ordine);

    @Mapping(target = "nomeCompletoCliente", expression = "java(ordine.getCliente().getNome() + \" \" + ordine.getCliente().getCognome())")
    @Mapping(target = "indirizzoCliente", source = "cliente.indirizzo")
    InfoOrdine toOrdineListItem(Ordine ordine);
}
