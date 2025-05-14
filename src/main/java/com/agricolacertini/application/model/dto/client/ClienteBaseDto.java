package com.agricolacertini.application.model.dto.client;

import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
public abstract class ClienteBaseDto {
    private String nome;
    private String cognome;
    private String indirizzo;
    @Pattern(
            regexp = "$|^\\+39\\s?3\\d{2}\\s?\\d{6,7}$",
            message = "Il numero di cellulare deve essere nel formato +39 3XX XXXXXX"
    )
    private String cellulare;
}
