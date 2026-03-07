package com.agricolacertini.application.model.api.clienti;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateDtoClient extends CreateDtoClient {
    private Long id;
}
