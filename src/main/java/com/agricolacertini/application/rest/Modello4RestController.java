package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.modello4.Modello4Response;
import com.agricolacertini.application.model.api.modello4.Modello4UpdateRequest;
import com.agricolacertini.business.service.Modello4Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/modello4")
public class Modello4RestController {

    private final Modello4Service modello4Service;

    @Autowired
    public Modello4RestController(Modello4Service modello4Service) {
        this.modello4Service = modello4Service;
    }

    @GetMapping
    public ResponseEntity<Modello4Response> getModello4(@RequestParam("ordineId") Long ordineId) {
        return ResponseEntity.ok(this.modello4Service.getModello4(ordineId));
    }

    @PutMapping
    public ResponseEntity<Void> updateModello4(
            @RequestParam("ordineId") Long ordineId,
            @RequestBody @Valid Modello4UpdateRequest request) {
        this.modello4Service.aggiornaModello4DaRichiesta(ordineId, request);
        return ResponseEntity.noContent().build();
    }
}
