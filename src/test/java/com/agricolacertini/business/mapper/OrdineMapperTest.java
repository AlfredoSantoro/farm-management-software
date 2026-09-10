package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.ordini.OrdineCreateRequest;
import com.agricolacertini.application.model.api.ordini.OrdineResponse;
import com.agricolacertini.application.model.api.ordini.OrdineUpdateRequest;
import com.agricolacertini.persistence.entity.Ordine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OrdineMapperTest {

    private OrdineMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OrdineMapperImpl();
    }

    @Test
    void toEntity_mapsSconto() {
        OrdineCreateRequest request = new OrdineCreateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setSconto(new BigDecimal("5.00"));

        Ordine entity = mapper.toEntity(request);

        assertThat(entity.getSconto()).isEqualTo(new BigDecimal("5.00"));
    }

    @Test
    void toEntity_scontoNullWhenNotProvided() {
        OrdineCreateRequest request = new OrdineCreateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);

        Ordine entity = mapper.toEntity(request);

        assertThat(entity.getSconto()).isNull();
    }

    @Test
    void updateOrdineFromDto_overwritesScontoWhenProvided() {
        Ordine entity = new Ordine();
        entity.setSconto(new BigDecimal("2.00"));

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        request.setSconto(new BigDecimal("7.50"));

        mapper.updateOrdineFromDto(request, entity);

        assertThat(entity.getSconto()).isEqualTo(new BigDecimal("7.50"));
    }

    @Test
    void updateOrdineFromDto_preservesExistingScontoWhenNotProvided() {
        Ordine entity = new Ordine();
        entity.setSconto(new BigDecimal("2.00"));

        OrdineUpdateRequest request = new OrdineUpdateRequest();
        request.setData(LocalDate.now());
        request.setIdCliente(1L);
        // sconto non impostato: null -> non deve sovrascrivere il valore gia' persistito

        mapper.updateOrdineFromDto(request, entity);

        assertThat(entity.getSconto()).isEqualTo(new BigDecimal("2.00"));
    }

    @Test
    void toOrdineResponse_mapsSconto() {
        Ordine entity = new Ordine();
        entity.setSconto(new BigDecimal("3.25"));

        OrdineResponse response = mapper.toOrdineResponse(entity);

        assertThat(response.getSconto()).isEqualTo(new BigDecimal("3.25"));
    }

    @Test
    void toOrdineResponse_scontoNullWhenNotSet() {
        Ordine entity = new Ordine();

        OrdineResponse response = mapper.toOrdineResponse(entity);

        assertThat(response.getSconto()).isNull();
    }
}