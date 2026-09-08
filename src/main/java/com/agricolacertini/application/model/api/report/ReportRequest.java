package com.agricolacertini.application.model.api.report;

import com.agricolacertini.application.model.domain.ReportType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReportRequest {
    private ReportType tipo;
    private LocalDate data;
    private Integer mese;
    private Integer anno;
}