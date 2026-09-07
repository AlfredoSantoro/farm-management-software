package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4RigaRequest;
import com.agricolacertini.application.model.api.modello4.Modello4RigaResponse;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.persistence.entity.Modello04;
import com.agricolacertini.persistence.entity.Modello4Riga;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface Modello4Mapper {

    Modello4Response toResponse(Modello04 entity);

    Modello4RigaResponse toRigaResponse(Modello4Riga riga);

    List<Modello4RigaResponse> toRigaResponseList(List<Modello4Riga> righe);

    // aggiorna solo i campi editabili dell'header: progressivo/nomeFile/serie/blobName/ordine/righe
    // restano quelli dell'entita' esistente (il modello04 non viene mai ricreato)
    @Mapping(target = "progressivo", ignore = true)
    @Mapping(target = "nomeFile", ignore = true)
    @Mapping(target = "serie", ignore = true)
    @Mapping(target = "blobName", ignore = true)
    @Mapping(target = "ordine", ignore = true)
    @Mapping(target = "righe", ignore = true)
    void updateModello4FromRequest(Modello4UpdateRequest dto, @MappingTarget Modello04 entity);

    // aggiorna solo i campi editabili della riga: id/modello4/idDettaglioOrdine non vengono mai toccati
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "modello4", ignore = true)
    @Mapping(target = "idDettaglioOrdine", ignore = true)
    void updateRigaFromRequest(Modello4RigaRequest dto, @MappingTarget Modello4Riga entity);
}