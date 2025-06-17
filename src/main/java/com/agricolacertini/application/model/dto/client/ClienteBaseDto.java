package com.agricolacertini.application.model.dto.client;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
public abstract class ClienteBaseDto {
    @NotNull
    private String nome;
    @NotNull
    private String cognome;
    @NotNull
    @Pattern(
            regexp = "^(\\+39)?3\\d{9}$",
            message = "Il numero di cellulare deve essere nel formato +393XXXXXXXX oppure 3XXXXXXXXX"
    )
    private String cellulare;
    @NotNull
    private String provincia;
    @NotNull
    private String comune;
    @NotNull
    private String indirizzo;
}
