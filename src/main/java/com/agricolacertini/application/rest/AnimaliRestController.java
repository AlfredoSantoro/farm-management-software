package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.animali.AnimaleDropdownDTO;
import com.agricolacertini.business.service.AnimaliService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/animali")
public class AnimaliRestController extends BaseRestController {

    private final AnimaliService animaliService;

    @Autowired
    public AnimaliRestController(AnimaliService animaliService) {
        this.animaliService = animaliService;
    }

    @GetMapping
    public ResponseEntity<List<AnimaleDropdownDTO>> getAll() {
        return ResponseEntity.ok(animaliService.getAll());
    }
}
