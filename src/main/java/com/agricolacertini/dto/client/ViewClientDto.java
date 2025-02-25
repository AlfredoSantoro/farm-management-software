package com.agricolacertini.dto.client;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class ViewClientDto extends BaseClientDto {
    private Long id;
}
