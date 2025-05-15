package com.agricolacertini.application.model.dto.client;

import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
public abstract class ClienteBaseDto {
    private String nome;
    private String cognome;
    private String indirizzo;
    @Pattern(
            regexp = "^(\\+39)?3\\d{9}$",
            message = "Il numero di cellulare deve essere nel formato +393XXXXXXXX oppure 3XXXXXXXXX"
    )
    private String cellulare;
}
