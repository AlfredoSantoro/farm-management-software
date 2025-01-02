package com.agricolacertini.dto.client;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateClientDto extends BaseClientDto {
    // TODO define validations
    private String province;
    private String fiscalCode;
}
