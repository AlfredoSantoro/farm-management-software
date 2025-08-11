package com.agricolacertini.application.model.dto.client;

import com.agricolacertini.application.model.PageInfo;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class SearchClientResponse {
    private List<SearchClientsDto> searchClientsDtoList;
    PageInfo pageInfo;
}
