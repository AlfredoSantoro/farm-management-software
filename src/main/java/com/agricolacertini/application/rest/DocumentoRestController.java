package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.domain.DocumentDto;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.business.service.DocumentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
    public ResponseEntity<byte[]> generaDocumento(
            @PathVariable DocumentoType type,
            @RequestParam("ordineId") Long ordineId) {
        byte[] pdf = documentoService.generaDocumento(type, ordineId);
        String filename = type.name() + "_" + ordineId + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename)
                        .build()
        );
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

    @GetMapping("/{ordineId}")
    public ResponseEntity<List<DocumentDto>> getDocumentiPerOrdine(@PathVariable Long ordineId) {
        return ResponseEntity.ok(this.documentoService.getDocumentiPerOrdine(ordineId));
    }
}

