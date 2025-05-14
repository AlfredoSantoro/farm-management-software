package com.agricolacertini.application.model.dto.client;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateDtoCliente extends CreateDtoCliente {
    private Long id;
}
