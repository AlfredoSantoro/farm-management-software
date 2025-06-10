package com.agricolacertini.application.model.dto.client;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreateDtoCliente extends ClienteBaseDto {
    @NotNull
    private String provincia;
    @NotNull
    private String comune;
    @Pattern(regexp = "^$|^[A-Z]{6}[0-9]{2}[A-EHLMPRST][0-9]{2}[A-Z][0-9]{3}[A-Z]$", message = "codice fiscale non valido")
    private String codiceFiscale;

}
