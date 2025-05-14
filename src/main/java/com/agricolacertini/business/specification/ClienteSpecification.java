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
        return ((root, query, builder) -> builder.like(root.get("nome"), "%" + nome + "%"));
    }

    protected Specification<ClienteEntity> getCognomeLikeSpec(String cognome) {
        return ((root, query, builder) -> builder.like(root.get("cognome"), "%" + cognome + "%"));
    }

    protected Specification<ClienteEntity> getIndirizzoLikeSpec(String indirizzo) {
        return ((root, query, builder) -> builder.like(root.get("indirizzo"), "%" + indirizzo + "%"));
    }

    public Specification<ClienteEntity> getNomeCognomeIndirizzoLikeSpecs(SearchData searchData) {
        Specification<ClienteEntity> filters = Specification.where(null);

        if (!Objects.isNull(searchData.getNome()) && !Strings.isBlank(searchData.getNome()))
            filters = filters.and(this.getNomeLikeSpec(searchData.getNome()));

        if (!Objects.isNull(searchData.getCognome()) && !Strings.isBlank(searchData.getCognome()))
            filters = filters.and(this.getNomeLikeSpec(searchData.getCognome()));

        if (!Objects.isNull(searchData.getIndirizzo()) && !Strings.isBlank(searchData.getIndirizzo()))
            filters = filters.and(this.getNomeLikeSpec(searchData.getIndirizzo()));

        return filters;
    }
}
