package com.agricolacertini.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientDto {
    private String name;
    private String surname;
    private String address;
    private String province;
    private String fiscalCode;
    private Boolean deleted;
}
