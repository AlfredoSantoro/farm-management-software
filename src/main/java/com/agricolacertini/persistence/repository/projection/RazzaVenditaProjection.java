package com.agricolacertini.persistence.repository.projection;

import java.math.BigDecimal;

public interface RazzaVenditaProjection {
    String getRazza();

    Long getQuantita();

    BigDecimal getTotale();
}