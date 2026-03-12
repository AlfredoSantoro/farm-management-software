package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.domain.DocumentDto;
import com.agricolacertini.application.model.domain.DocumentoGenerationResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.business.service.DocumentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/documenti")
public class DocumentoRestController {

    private final DocumentoService documentoService;

    @Autowired
    public DocumentoRestController(DocumentoService documentoService) {
        this.documentoService = documentoService;
    }

    @PostMapping("/{type}")
    public ResponseEntity<DocumentoGenerationResult> generaDocumento(
            @PathVariable DocumentoType type,
            @RequestParam("ordineId") Long ordineId) {

        DocumentoGenerationResult res = documentoService.generaDocumento(type, ordineId);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{ordineId}")
    public ResponseEntity<List<DocumentDto>> getDocumentiPerOrdine(@PathVariable Long ordineId) {
        return ResponseEntity.ok(this.documentoService.getDocumentiPerOrdine(ordineId));
    }
}

