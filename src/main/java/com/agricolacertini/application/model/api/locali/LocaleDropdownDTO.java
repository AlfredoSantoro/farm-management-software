package com.agricolacertini.application.model.api.locali;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LocaleDropdownDTO {
    private Long id;
    private String nome;
}
