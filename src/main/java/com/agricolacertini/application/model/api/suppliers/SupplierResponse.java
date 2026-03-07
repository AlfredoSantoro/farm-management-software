package com.agricolacertini.application.model.api.suppliers;

import com.agricolacertini.application.model.api.PageInfo;
import com.agricolacertini.persistence.entity.Fornitore;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class SupplierResponse {
    private List<Fornitore> supplierEntities;
    PageInfo pageInfo;
}
