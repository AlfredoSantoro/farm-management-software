package com.agricolacertini.application.model.api.animali;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnimaleDropdownDTO {
    private Long id;
    private String razza;
}
