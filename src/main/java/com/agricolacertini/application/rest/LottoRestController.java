package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.dto.lotti.DashboardLocaliDto;
import com.agricolacertini.application.model.dto.lotti.LottoDTO;
import com.agricolacertini.application.model.dto.lotti.LottoDTOUpdate;
import com.agricolacertini.business.service.LottoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lotti")
public class LottoRestController extends BaseRestController {

    private final LottoService lottoService;

    @Autowired
    public LottoRestController(LottoService lottoService) {
        this.lottoService = lottoService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardLocaliDto> getDashboardData() {
        return ResponseEntity.ok(lottoService.getDashboardData());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LottoDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.lottoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<LottoDTO> create(@RequestBody LottoDTO dto) {
        LottoDTO created = this.lottoService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LottoDTO> update(@PathVariable Long id, @RequestBody LottoDTOUpdate lottoDTOUpdate) {
        return ResponseEntity.ok(this.lottoService.update(id, lottoDTOUpdate));
    }
}
