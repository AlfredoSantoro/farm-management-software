package com.agricolacertini.application.model.dto.client;

import lombok.*;

@Data
public class RicercaClientiDto {
    private Long id;
    private String nome;
    private String cognome;
    private String indirizzo;
}
