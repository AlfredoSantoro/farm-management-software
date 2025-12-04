package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.dto.LottoDTO;
import com.agricolacertini.application.model.dto.LocaleDashboardDTO;
import com.agricolacertini.business.service.LottoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/allocamenti")
@RequiredArgsConstructor
public class LottoRestController extends BaseRestController {

    private final LottoService service;

    // 1. GET ALL
    @GetMapping
    public ResponseEntity<List<LottoDTO>> getAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<LocaleDashboardDTO>> getDashboardData() {
        return ResponseEntity.ok(service.getDashboardData());
    }

    // 2. GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<LottoDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.service.findById(id));
    }

    // 3. POST (Creazione)
    @PostMapping
    public ResponseEntity<LottoDTO> create(@RequestBody LottoDTO dto) {
        LottoDTO created = this.service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 4. PUT (Modifica completa)
    @PutMapping("/{id}")
    public ResponseEntity<LottoDTO> update(@PathVariable Long id, @RequestBody LottoDTO dto) {
        return ResponseEntity.ok(this.service.update(id, dto));
    }
}
