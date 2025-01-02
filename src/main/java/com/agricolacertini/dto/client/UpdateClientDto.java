package com.agricolacertini.dto.client;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateClientDto extends CreateClientDto {
    private Long id;
}
