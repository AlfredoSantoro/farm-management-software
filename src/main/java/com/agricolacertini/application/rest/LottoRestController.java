package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.lotti.DashboardLocaliDto;
import com.agricolacertini.application.model.api.lotti.LottoDTODashboard;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserInput;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserUpdate;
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
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(lottoService.getDashboardData());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LottoDTODashboard> getById(@PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.lottoService.findById(id));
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
