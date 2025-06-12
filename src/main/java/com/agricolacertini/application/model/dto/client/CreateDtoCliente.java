package com.agricolacertini.application.model.dto.client;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreateDtoCliente extends ClienteBaseDto {
    @NotNull
    private String provincia;
    @NotNull
    private String comune;
    private String codiceFiscale;

}
