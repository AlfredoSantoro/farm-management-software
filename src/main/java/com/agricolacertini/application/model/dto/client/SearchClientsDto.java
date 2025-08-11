package com.agricolacertini.application.model.dto.client;

import lombok.*;

@Data
public class SearchClientsDto {
    private Long id;
    private String nome;
    private String cognome;
    private String indirizzo;
}
