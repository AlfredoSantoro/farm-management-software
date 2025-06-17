package com.agricolacertini.application.model.dto.client;

import lombok.*;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreateDtoCliente extends ClienteBaseDto {
    private String codiceFiscale;
    private LocalDate dataNascita;
    private String codiceIdentificativoAsl;
}
