package com.agricolacertini.application.model.dto.client;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateDtoClient extends CreateDtoClient {
    private Long id;
}
