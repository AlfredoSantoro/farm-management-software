package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.locali.LocaleDropdownDTO;
import com.agricolacertini.business.service.LocaliService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/locali")
public class LocaliRestController extends BaseRestController {

    private final LocaliService localiService;

    @Autowired
    public LocaliRestController(LocaliService localiService) {
        this.localiService = localiService;
    }

    @GetMapping
    public ResponseEntity<List<LocaleDropdownDTO>> getAll() {
        return ResponseEntity.ok(this.localiService.getAll());
    }
}
