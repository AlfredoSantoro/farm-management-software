package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.dto.AllocamentoDTO;
import com.agricolacertini.application.model.dto.LocaleDashboardDTO;
import com.agricolacertini.business.service.AllocamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/allocamenti")
@RequiredArgsConstructor
public class AllocamentoRestController extends BaseRestController {

    private final AllocamentoService service;

    // 1. GET ALL
    @GetMapping
    public ResponseEntity<List<AllocamentoDTO>> getAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<LocaleDashboardDTO>> getDashboardData() {
        return ResponseEntity.ok(service.getDashboardData());
    }

    // 2. GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<AllocamentoDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.service.findById(id));
    }

    // 3. POST (Creazione)
    @PostMapping
    public ResponseEntity<AllocamentoDTO> create(@RequestBody AllocamentoDTO dto) {
        AllocamentoDTO created = this.service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 4. PUT (Modifica completa)
    @PutMapping("/{id}")
    public ResponseEntity<AllocamentoDTO> update(@PathVariable Long id, @RequestBody AllocamentoDTO dto) {
        return ResponseEntity.ok(this.service.update(id, dto));
    }
}
