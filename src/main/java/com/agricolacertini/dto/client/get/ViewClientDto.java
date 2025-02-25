package com.agricolacertini.dto.client.get;

import com.agricolacertini.dto.client.BaseClientDto;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class ViewClientDto extends BaseClientDto {
    private Long id;
}
