package com.agricolacertini.application.model.dto.suppliers;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.persistence.entity.SupplierEntity;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class SupplierResponse {
    private List<SupplierEntity> supplierEntities;
    PageInfo pageInfo;
}
