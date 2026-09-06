package com.agricolacertini.application.model.api.ordini;

import com.agricolacertini.application.model.domain.OrdineType;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdineUpdateResponse {
    private Long id;
    private OrdineType orderType;
    private byte[] modello04;
}
