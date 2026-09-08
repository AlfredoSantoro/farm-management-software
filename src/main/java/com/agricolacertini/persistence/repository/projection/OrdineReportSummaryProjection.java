package com.agricolacertini.persistence.repository.projection;

import java.math.BigDecimal;

public interface OrdineReportSummaryProjection {
    Long getNumeroOrdini();

    BigDecimal getTotaleSpesaMangime();

    BigDecimal getTotaleSpesaScatole();
}