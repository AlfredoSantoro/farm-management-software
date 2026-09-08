package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.report.ReportRequest;
import com.agricolacertini.application.model.api.report.ReportResponse;
import com.agricolacertini.business.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/report")
public class ReportRestController {

    private final ReportService reportService;

    @Autowired
    public ReportRestController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportResponse> generaReport(@RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.generaReport(request));
    }
}