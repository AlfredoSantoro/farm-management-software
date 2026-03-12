package com.agricolacertini.application.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {
    private String type;
    private String nomeFile;
    private String blobUrl;
}
