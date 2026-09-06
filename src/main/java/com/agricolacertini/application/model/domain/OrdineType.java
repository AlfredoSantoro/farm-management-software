package com.agricolacertini.application.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum OrdineType {
    @JsonProperty("macellato")
    MACELLATO,
    @JsonProperty("al_dettaglio")
    AL_DETTAGLIO
}