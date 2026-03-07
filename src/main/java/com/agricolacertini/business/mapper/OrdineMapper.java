package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.persistence.entity.DettaglioOrdine;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Ordine;
import com.agricolacertini.persistence.entity.SchedaVaccinazione;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface OrdineMapper {

    // create
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "stato", constant = "COMPLETATO")
    Ordine toEntity(OrdineCreateRequest dto);

    // update: aggiorno i campi base, non i dettagli
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateOrdineFromDto(OrdineUpdateRequest dto, @MappingTarget Ordine entity);

    @Mapping(target = "lotto", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ordine", ignore = true)
    DettaglioOrdine toDettaglioEntity(DettaglioOrdineRequest dto);

    DettaglioOrdineResponse toDettaglioResponse(DettaglioOrdine entity);

    List<DettaglioOrdineResponse> toDettaglioResponseList(List<DettaglioOrdine> entities);

    // response singolo ordine
    @Mapping(target = "dettagli", ignore = true) // settiamo dopo
    @Mapping(target = "hasModello04", expression = "java(modello04 != null)")
    @Mapping(target = "hasSchedaVaccinazione", expression = "java(scheda != null)")
    OrdineResponse toOrdineResponse(Ordine ordine,
                                    List<DettaglioOrdine> dettagli,
                                    Modello04 modello04,
                                    SchedaVaccinazione scheda);

    // paginato (solo testata)
    @Mapping(target = "hasModello04", expression = "java(modello04 != null)")
    @Mapping(target = "hasSchedaVaccinazione", expression = "java(scheda != null)")
    OrdineListItemResponse toOrdineListItem(Ordine ordine,
                                            Modello04 modello04,
                                            SchedaVaccinazione scheda);
}
