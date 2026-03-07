package com.agricolacertini.application.model.api;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PageInfo {
    private int pageNumber;
    private int pageSize;
    private int totalPages;
    private long totalElements;
}
