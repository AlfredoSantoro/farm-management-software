package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Modello4DTO {
    private Long progressivo;
    private List<Modello4RigheAnimaliDto> righeAnimali;
}
