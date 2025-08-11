package com.agricolacertini.business.specification;

import com.agricolacertini.application.model.dto.client.SearchData;
import com.agricolacertini.persistence.entity.ClientEntity;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class ClientSpecification {

    protected Specification<ClientEntity> getNomeLikeSpec(String nome) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
    }

    protected Specification<ClientEntity> getCognomeLikeSpec(String cognome) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("cognome")), "%" + cognome.toLowerCase() + "%"));
    }

    protected Specification<ClientEntity> getIndirizzoLikeSpec(String indirizzo) {
        return ((root, query, builder) -> builder.like(builder.lower(root.get("indirizzo")), "%" + indirizzo.toLowerCase() + "%"));
    }

    public Specification<ClientEntity> getNomeCognomeIndirizzoLikeSpecs(SearchData searchData) {
        Specification<ClientEntity> filters = Specification.where(this.getClientiNonEliminati());

        if (!Objects.isNull(searchData.getNome()) && !Strings.isBlank(searchData.getNome()))
            filters = filters.and(this.getNomeLikeSpec(searchData.getNome()));

        if (!Objects.isNull(searchData.getCognome()) && !Strings.isBlank(searchData.getCognome()))
            filters = filters.and(this.getCognomeLikeSpec(searchData.getCognome()));

        if (!Objects.isNull(searchData.getIndirizzo()) && !Strings.isBlank(searchData.getIndirizzo()))
            filters = filters.and(this.getIndirizzoLikeSpec(searchData.getIndirizzo()));

        return filters;
    }

    private Specification<ClientEntity> getClientiNonEliminati() {
        return ((root, query, builder) -> builder.isFalse(root.get("eliminato")));
    }
}
