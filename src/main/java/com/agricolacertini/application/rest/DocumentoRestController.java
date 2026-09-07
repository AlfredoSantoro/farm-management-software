package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.domain.DocumentiVenditaResult;
import com.agricolacertini.application.model.domain.DocumentoType;
import com.agricolacertini.business.service.DocumentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        DocumentiVenditaResult documenti = documentoService.generaDocumentiVendita(type, ordineId);
        byte[] pdf = type == DocumentoType.SCHEDAVACCINAZIONE ? documenti.getSchedaVaccinazione() : documenti.getModello04();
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

    @GetMapping("/modello4/{ordineId}")
    public ResponseEntity<byte[]> getModello4Pdf(@PathVariable Long ordineId) {
        byte[] pdf = documentoService.generaPdfModello4Esistente(ordineId);
        String filename = "MODELLO4_" + ordineId + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(filename)
                        .build()
        );
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

//    @GetMapping("/{ordineId}/documenti-zip")
//    public ResponseEntity<byte[]> getDocumentiPerOrdine(@PathVariable Long ordineId) throws IOException {
//        DocumentDto documentDto = this.documentoService.getDocumentiPerOrdine(ordineId);
//
//        if (documentDto == null || (documentDto.getModello4Pdf() == null && documentDto.getSchedaVaccinazionePdf() == null)) {
//            return ResponseEntity.notFound().build();
//        }
//
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
//            if (documentDto.getModello4Pdf() != null) {
//                zos.putNextEntry(new ZipEntry("modello4.pdf"));
//                zos.write(documentDto.getModello4Pdf());
//                zos.closeEntry();
//            }
//            if (documentDto.getSchedaVaccinazionePdf() != null) {
//                zos.putNextEntry(new ZipEntry("scheda-vaccinazione.pdf"));
//                zos.write(documentDto.getSchedaVaccinazionePdf());
//                zos.closeEntry();
//            }
//        }
//
//        byte[] zipBytes = baos.toByteArray();
//
//        return ResponseEntity
//                .ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        "attachment; filename=\"documenti-ordine-" + ordineId + ".zip\"")
//                .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                .body(zipBytes);
//    }
}

