package com.agricolacertini.application.model.domain;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DocumentoGenerationResult {
    private String nomeFile;
    private String blobName;
}

