package com.agricolacertini.dto.client.put;

import com.agricolacertini.dto.client.post.CreateClientDto;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateClientDto extends CreateClientDto {
    private Long id;
}
