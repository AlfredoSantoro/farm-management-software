package com.agricolacertini.application.model.dto.client;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class ViewDtoCliente extends ClienteBaseDto {
    private Long id;
}
