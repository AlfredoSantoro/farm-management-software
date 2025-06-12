package com.agricolacertini.business.specification;

import com.agricolacertini.application.model.dto.client.SearchData;
import com.agricolacertini.persistence.entity.ClienteEntity;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class ClienteSpecification {

    protected Specification<ClienteEntity> getNomeLikeSpec(String nome) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
    }

    protected Specification<ClienteEntity> getCognomeLikeSpec(String cognome) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("cognome")), "%" + cognome.toLowerCase() + "%"));
    }

    protected Specification<ClienteEntity> getIndirizzoLikeSpec(String indirizzo) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("indirizzo")), "%" + indirizzo.toLowerCase() + "%"));
    }

    public Specification<ClienteEntity> getNomeCognomeIndirizzoLikeSpecs(SearchData searchData) {
        Specification<ClienteEntity> filters = Specification.where(this.getClientiNonEliminati());

        if (!Objects.isNull(searchData.getNome()) && !Strings.isBlank(searchData.getNome()))
            filters = filters.and(this.getNomeLikeSpec(searchData.getNome()));

        if (!Objects.isNull(searchData.getCognome()) && !Strings.isBlank(searchData.getCognome()))
            filters = filters.and(this.getCognomeLikeSpec(searchData.getCognome()));

        if (!Objects.isNull(searchData.getIndirizzo()) && !Strings.isBlank(searchData.getIndirizzo()))
            filters = filters.and(this.getIndirizzoLikeSpec(searchData.getIndirizzo()));

        return filters;
    }

    private Specification<ClienteEntity> getClientiNonEliminati() {
        return ((root, query, builder) -> builder.isFalse(root.get("eliminato")));
    }
}
