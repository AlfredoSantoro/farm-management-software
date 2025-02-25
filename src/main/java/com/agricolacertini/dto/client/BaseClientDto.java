package com.agricolacertini.dto.client;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseClientDto {
    // TODO define validations
    private String name;
    private String surname;
    private String address;
}
