package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.lotti.*;
import com.agricolacertini.business.service.LottoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lotti")
public class LottoRestController extends BaseRestController {

    private final LottoService lottoService;

    @Autowired
    public LottoRestController(LottoService lottoService) {
        this.lottoService = lottoService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardLocaliDTO> getDashboardData() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(lottoService.getDashboardData());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LottoDTODashboard> getById(@PathVariable Long id) {
        LottoDTODashboard lottoDTODashboard = this.lottoService.findById(id);
        return lottoDTODashboard == null ? ResponseEntity.status(HttpStatus.NOT_FOUND).build()
                : ResponseEntity.status(HttpStatus.OK).body(lottoDTODashboard);
    }

    @GetMapping("/locale/{localeId}")
    public ResponseEntity<List<LottiLocaleDTO>> findLottyByLocale(@PathVariable Long localeId) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.lottoService.findLottiByLocale(localeId));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody LottoDTOUserInput lottoDTOUserInput) {
        this.lottoService.create(lottoDTOUserInput);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody LottoDTOUserUpdate lottoDTOUpdate) {
        this.lottoService.update(id, lottoDTOUpdate);
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }
}
