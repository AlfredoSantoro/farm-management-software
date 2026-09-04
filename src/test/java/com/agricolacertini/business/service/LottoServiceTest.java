package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.lotti.LottiLocaleDTO;
import com.agricolacertini.business.mapper.LottoMapper;
import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import com.agricolacertini.persistence.repository.LottoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LottoServiceTest {

    @Mock
    private LottoRepository lottoRepository;
    @Mock
    private FornitoreRepository fornitoreRepository;
    @Mock
    private LocaleRepository localeRepository;
    @Mock
    private AnimaleRepository animaleRepository;
    @Mock
    private LottoMapper mapper;

    @InjectMocks
    private LottoService lottoService;

    @Test
    void findLottiByLocale_returnsDtoWithQuantita() {
        Long localeId = 3L;
        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(37);

        LottiLocaleDTO dto = new LottiLocaleDTO();
        dto.setIdLotto(10L);
        dto.setQuantita(37);

        when(lottoRepository.findByLocaleIdAndQuantitaCorrenteGreaterThan(localeId, 0))
                .thenReturn(List.of(lotto));
        when(mapper.toLottiLocaleDTO(lotto)).thenReturn(dto);

        List<LottiLocaleDTO> result = lottoService.findLottiByLocale(localeId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getQuantita()).isEqualTo(37);
    }
}