package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.ordini.OrdineCreateRequest;
import com.agricolacertini.application.model.api.ordini.OrdineListItemResponse;
import com.agricolacertini.application.model.api.ordini.OrdineResponse;
import com.agricolacertini.application.model.api.ordini.OrdineUpdateRequest;
import com.agricolacertini.application.model.domain.OrdineType;
import com.agricolacertini.business.service.OrdineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ordini")
public class OrdineRestController {

    private final OrdineService ordineService;

    @Autowired
    public OrdineRestController(OrdineService ordineService) {
        this.ordineService = ordineService;
    }

    @PostMapping
    public ResponseEntity<OrdineResponse> createOrdine(
            @RequestBody @Valid OrdineCreateRequest request,
            @RequestParam(name = "generaDocumenti", defaultValue = "false") boolean generaDocumenti) {
        return ResponseEntity.ok(this.ordineService.createOrdine(request, generaDocumenti));
    }

    @GetMapping
    public ResponseEntity<Page<OrdineListItemResponse>> listOrdini(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(this.ordineService.listOrdini(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdineResponse> getOrdine(@PathVariable Long id) {
        return ResponseEntity.ok(this.ordineService.getOrdine(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrdineResponse> updateOrdine(
            @PathVariable Long id,
            @RequestBody @Valid OrdineUpdateRequest request,
            @RequestParam(name = "generaDocumenti", defaultValue = "false") boolean generaDocumenti) {
        return ResponseEntity.ok(this.ordineService.updateOrdine(id, request, generaDocumenti));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchStatoOrdine(
            @PathVariable Long id,
            @RequestParam(name = "stato", defaultValue = "VENDUTO") OrdineType statoOrdine) {
        this.ordineService.patchStatoOrdine(id, statoOrdine);
        return ResponseEntity.ok().build();
    }
}

