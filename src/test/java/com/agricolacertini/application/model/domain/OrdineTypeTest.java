package com.agricolacertini.application.model.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrdineTypeTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void deserializesFrontendValues() throws Exception {
        assertThat(objectMapper.readValue("\"macellato\"", OrdineType.class)).isEqualTo(OrdineType.MACELLATO);
        assertThat(objectMapper.readValue("\"al_dettaglio\"", OrdineType.class)).isEqualTo(OrdineType.AL_DETTAGLIO);
    }

    @Test
    void serializesToFrontendValues() throws Exception {
        assertThat(objectMapper.writeValueAsString(OrdineType.MACELLATO)).isEqualTo("\"macellato\"");
        assertThat(objectMapper.writeValueAsString(OrdineType.AL_DETTAGLIO)).isEqualTo("\"al_dettaglio\"");
    }
}
