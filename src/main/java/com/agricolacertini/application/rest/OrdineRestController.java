package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.ordini.*;
import com.agricolacertini.application.model.domain.StatoOrdine;
import com.agricolacertini.business.service.OrdineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ordini")
public class OrdineRestController {

    private final OrdineService ordineService;

    @Autowired
    public OrdineRestController(OrdineService ordineService) {
        this.ordineService = ordineService;
    }

    @PostMapping
    public ResponseEntity<OrdineCreateResponse> createOrdine(
            @RequestBody @Valid OrdineCreateRequest request) {
        return ResponseEntity.ok(this.ordineService.createOrdine(request));
    }

    @GetMapping
    public ResponseEntity<List<InfoOrdine>> listOrdini(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(this.ordineService.listOrdini(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdineResponse> getOrdine(@PathVariable Long id) {
        return ResponseEntity.ok(this.ordineService.getOrdine(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrdineUpdateResponse> updateOrdine(
            @PathVariable Long id,
            @RequestBody @Valid OrdineUpdateRequest request) {
        return ResponseEntity.ok(this.ordineService.updateOrdine(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchStatoOrdine(
            @PathVariable Long id,
            @RequestParam(name = "stato", defaultValue = "VENDUTO") StatoOrdine statoOrdine) {
        this.ordineService.patchStatoOrdine(id, statoOrdine);
        return ResponseEntity.ok().build();
    }
}

