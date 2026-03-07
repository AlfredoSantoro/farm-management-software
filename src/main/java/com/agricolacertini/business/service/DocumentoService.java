package com.agricolacertini.business.service;


import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.persistence.entity.Ordine;
import org.springframework.stereotype.Service;

@Service
public class DocumentoService {

    // stub: qui un domani chiamerai il microservizio esterno e Blob Storage
    public DocumentoGenerationResult generaDocumento(DocumentoType type, Ordine ordine) {
        // MOCK: nome file fittizio + URL fittizio Blob
        String nome = type.name() + "_ORDINE_" + ordine.getId() + ".pdf";
        String url = "https://blob.example.com/container/" + nome;
        DocumentoGenerationResult result = new DocumentoGenerationResult();
        result.setNomeFile(nome);
        result.setBlobUrl(url);
        return result;
    }
}

