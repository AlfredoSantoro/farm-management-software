package com.agricolacertini.application.model.api.clienti;

import lombok.*;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreateDtoClient extends ClientBaseDto {
    private String codiceFiscale;
    private LocalDate dataNascita;
    private String codiceIdentificativoAsl;
}
