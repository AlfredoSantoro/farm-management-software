package com.agricolacertini.application.model.dto.suppliers;

import com.agricolacertini.application.model.PageInfo;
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
