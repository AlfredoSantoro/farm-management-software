package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.ordini.OrdineCreateRequest;
import com.agricolacertini.application.model.api.ordini.OrdineListItemResponse;
import com.agricolacertini.application.model.api.ordini.OrdineResponse;
import com.agricolacertini.application.model.api.ordini.OrdineUpdateRequest;
import com.agricolacertini.business.service.OrdineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    public OrdineResponse createOrdine(
            @RequestBody @Valid OrdineCreateRequest request,
            @RequestParam(name = "generaDocumenti", defaultValue = "false") boolean generaDocumenti) {
        return ordineService.createOrdine(request, generaDocumenti);
    }

    @GetMapping
    public Page<OrdineListItemResponse> listOrdini(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ordineService.listOrdini(pageable);
    }

    @GetMapping("/{id}")
    public OrdineResponse getOrdine(@PathVariable Long id) {
        return ordineService.getOrdine(id);
    }

    @PutMapping("/{id}")
    public OrdineResponse updateOrdine(
            @PathVariable Long id,
            @RequestBody @Valid OrdineUpdateRequest request,
            @RequestParam(name = "generaDocumenti", defaultValue = "false") boolean generaDocumenti) {
        return ordineService.updateOrdine(id, request, generaDocumenti);
    }
}

