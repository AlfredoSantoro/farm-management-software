package com.agricolacertini.dto.client.post;

import com.agricolacertini.dto.client.BaseClientDto;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreateClientDto extends BaseClientDto {
    // TODO define validations
    private String province;
    private String fiscalCode;
}
