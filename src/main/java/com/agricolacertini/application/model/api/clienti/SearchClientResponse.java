package com.agricolacertini.application.model.api.clienti;

import com.agricolacertini.application.model.api.PageInfo;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class SearchClientResponse {
    private List<SearchClientsDto> searchClientsDtoList;
    PageInfo pageInfo;
}
